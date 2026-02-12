package com.healthapp.adapter.outbound.datasource.pfaf;

import com.healthapp.adapter.outbound.datasource.pfaf.dto.PfafPlantResponse;
import com.healthapp.adapter.outbound.datasource.pfaf.dto.PfafSearchResponse;
import com.healthapp.adapter.outbound.retry.ExponentialBackoffRetryPolicy;
import com.healthapp.adapter.outbound.retry.PermanentException;
import com.healthapp.adapter.outbound.retry.RetryableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

/**
 * REST API client for PFAF (Plants for a Future) API.
 * Handles authentication, rate limiting, and retry logic.
 * Story 1.6: PFAF Source Adapter
 */
@Component
public class PfafApiClient {

    private static final Logger logger = LoggerFactory.getLogger(PfafApiClient.class);

    private final WebClient webClient;
    private final PfafRateLimiter rateLimiter;
    private final ExponentialBackoffRetryPolicy retryPolicy;

    @Value("${pfaf.api.key:#{null}}")
    private String apiKey;

    public PfafApiClient(
            @Value("${pfaf.api.base-url:https://pfaf.org/api/v1}") String baseUrl,
            PfafRateLimiter rateLimiter,
            ExponentialBackoffRetryPolicy retryPolicy) {

        this.webClient = WebClient.builder()
            .baseUrl(baseUrl)
            .defaultHeader("Accept", "application/json")
            .build();

        this.rateLimiter = rateLimiter;
        this.retryPolicy = retryPolicy;
    }

    /**
     * Search plants by query with pagination.
     *
     * @param query search query (can be empty for all plants)
     * @param pageNumber page number (1-indexed)
     * @param pageSize number of results per page
     * @return search response with plants
     * @throws PfafApiException if API request fails
     */
    public PfafSearchResponse searchPlants(String query, int pageNumber, int pageSize)
            throws PfafApiException {

        String endpoint = "/plants/search";
        logger.debug("Searching plants: query='{}', page={}, size={}", query, pageNumber, pageSize);

        try {
            return retryPolicy.execute(() -> {
                try {
                    // Apply rate limiting
                    rateLimiter.acquire();

                    // Execute API call
                    PfafSearchResponse response = webClient.get()
                        .uri(uriBuilder -> {
                            var builder = uriBuilder
                                .path(endpoint)
                                .queryParam("page", pageNumber)
                                .queryParam("limit", pageSize);

                            if (query != null && !query.isEmpty()) {
                                builder.queryParam("q", query);
                            }

                            if (apiKey != null && !apiKey.isEmpty()) {
                                builder.queryParam("api_key", apiKey);
                            }

                            return builder.build();
                        })
                        .retrieve()
                        .bodyToMono(PfafSearchResponse.class)
                        .timeout(Duration.ofSeconds(30))
                        .block();

                    if (response == null || response.getPlants() == null) {
                        throw new PermanentException("Empty response or missing plants array", null);
                    }

                    logger.debug("Search returned {} plants", response.getPlants().size());
                    return response;

                } catch (WebClientResponseException e) {
                    throw convertHttpError(endpoint, e);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RetryableException("Request timeout", e);
                }
            });
        } catch (RetryableException e) {
            throw PfafApiException.apiUnavailable(endpoint, null, e.getCause());
        } catch (PermanentException e) {
            throw PfafApiException.invalidResponse(endpoint, e.getMessage());
        }
    }

    /**
     * Get a plant by ID.
     *
     * @param plantId PFAF plant ID
     * @return plant data
     * @throws PfafApiException if API request fails
     */
    public PfafPlantResponse getPlant(Long plantId) throws PfafApiException {
        String endpoint = "/plants/" + plantId;
        logger.debug("Fetching plant: id={}", plantId);

        try {
            return retryPolicy.execute(() -> {
                try {
                    // Apply rate limiting
                    rateLimiter.acquire();

                    // Execute API call
                    PfafPlantResponse response = webClient.get()
                        .uri(uriBuilder -> {
                            var builder = uriBuilder.path(endpoint);

                            if (apiKey != null && !apiKey.isEmpty()) {
                                builder.queryParam("api_key", apiKey);
                            }

                            return builder.build();
                        })
                        .retrieve()
                        .bodyToMono(PfafPlantResponse.class)
                        .timeout(Duration.ofSeconds(30))
                        .block();

                    if (response == null) {
                        throw new PermanentException("Empty response", null);
                    }

                    return response;

                } catch (WebClientResponseException e) {
                    throw convertHttpError(endpoint, e);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RetryableException("Request timeout", e);
                }
            });
        } catch (RetryableException e) {
            throw PfafApiException.apiUnavailable(endpoint, null, e.getCause());
        } catch (PermanentException e) {
            throw PfafApiException.invalidResponse(endpoint, e.getMessage());
        }
    }

    /**
     * Convert HTTP error to appropriate retry exception type.
     */
    private Exception convertHttpError(String endpoint, WebClientResponseException e) {
        int statusCode = e.getStatusCode().value();

        return switch (statusCode) {
            case 401, 403 -> new PermanentException(
                "HTTP " + statusCode + ": Authentication or authorization failed", e, statusCode
            );
            case 429 -> new RetryableException(
                "HTTP 429: Rate limit exceeded", e, 429
            );
            default -> {
                if (statusCode >= 500) {
                    yield new RetryableException(
                        "HTTP " + statusCode + ": Server error", e, statusCode
                    );
                } else {
                    yield new PermanentException(
                        "HTTP " + statusCode + ": Client error", e, statusCode
                    );
                }
            }
        };
    }

    /**
     * Handle HTTP error responses.
     */
    private PfafApiException handleHttpError(String endpoint, WebClientResponseException e) {
        int statusCode = e.getStatusCode().value();

        if (statusCode == 401) {
            return PfafApiException.authenticationFailed(endpoint);
        } else if (statusCode == 429) {
            return PfafApiException.rateLimitExceeded(endpoint);
        } else {
            return PfafApiException.apiUnavailable(endpoint, statusCode, e);
        }
    }

    /**
     * Get rate limiter status.
     */
    public int getRemainingRequests() {
        return rateLimiter.getRemainingRequests();
    }

    /**
     * Reset rate limiter (for testing).
     */
    public void resetRateLimiter() {
        rateLimiter.reset();
    }
}
