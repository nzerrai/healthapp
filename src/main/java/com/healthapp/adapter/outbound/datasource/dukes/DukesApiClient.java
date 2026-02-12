package com.healthapp.adapter.outbound.datasource.dukes;

import com.healthapp.adapter.outbound.datasource.dukes.dto.DukesCompoundResponse;
import com.healthapp.adapter.outbound.datasource.dukes.dto.DukesSearchResponse;
import com.healthapp.adapter.outbound.retry.ExponentialBackoffRetryPolicy;
import com.healthapp.adapter.outbound.retry.PermanentException;
import com.healthapp.adapter.outbound.retry.RetryableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.List;

/**
 * REST API client for Duke's Phytochemical Database API.
 * Handles authentication, rate limiting, and retry logic.
 * Story 1.6: Duke's Source Adapter
 */
@Component
public class DukesApiClient {

    private static final Logger logger = LoggerFactory.getLogger(DukesApiClient.class);

    private final WebClient webClient;
    private final DukesRateLimiter rateLimiter;
    private final ExponentialBackoffRetryPolicy retryPolicy;

    @Value("${dukes.api.key:#{null}}")
    private String apiKey;

    public DukesApiClient(
            @Value("${dukes.api.base-url:https://phytochem.nal.usda.gov/api}") String baseUrl,
            DukesRateLimiter rateLimiter,
            ExponentialBackoffRetryPolicy retryPolicy) {

        this.webClient = WebClient.builder()
            .baseUrl(baseUrl)
            .defaultHeader("Accept", "application/json")
            .build();

        this.rateLimiter = rateLimiter;
        this.retryPolicy = retryPolicy;
    }

    /**
     * Search compounds by query with pagination.
     *
     * @param query search query (can be empty for all compounds)
     * @param pageNumber page number (1-indexed)
     * @param pageSize number of results per page
     * @return search response with compounds
     * @throws DukesApiException if API request fails
     */
    public DukesSearchResponse searchCompounds(String query, int pageNumber, int pageSize)
            throws DukesApiException {

        String endpoint = "/compounds/search";
        logger.debug("Searching compounds: query='{}', page={}, size={}", query, pageNumber, pageSize);

        try {
            return retryPolicy.execute(() -> {
                try {
                    // Apply rate limiting
                    rateLimiter.acquire();

                    // Execute API call
                    DukesSearchResponse response = webClient.get()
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
                        .bodyToMono(DukesSearchResponse.class)
                        .timeout(Duration.ofSeconds(30))
                        .block();

                    if (response == null || response.getCompounds() == null) {
                        throw new PermanentException("Empty response or missing compounds array", null);
                    }

                    logger.debug("Search returned {} compounds", response.getCompounds().size());
                    return response;

                } catch (WebClientResponseException e) {
                    throw convertHttpError(endpoint, e);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RetryableException("Request timeout", e);
                }
            });
        } catch (RetryableException e) {
            throw DukesApiException.apiUnavailable(endpoint, null, e.getCause());
        } catch (PermanentException e) {
            throw DukesApiException.invalidResponse(endpoint, e.getMessage());
        }
    }

    /**
     * Get a compound by ID.
     *
     * @param compoundId Duke's compound ID
     * @return compound data with plant associations
     * @throws DukesApiException if API request fails
     */
    public DukesCompoundResponse getCompound(Long compoundId) throws DukesApiException {
        String endpoint = "/compounds/" + compoundId;
        logger.debug("Fetching compound: id={}", compoundId);

        try {
            return retryPolicy.execute(() -> {
                try {
                    // Apply rate limiting
                    rateLimiter.acquire();

                    // Execute API call
                    DukesCompoundResponse response = webClient.get()
                        .uri(uriBuilder -> {
                            var builder = uriBuilder.path(endpoint);

                            if (apiKey != null && !apiKey.isEmpty()) {
                                builder.queryParam("api_key", apiKey);
                            }

                            return builder.build();
                        })
                        .retrieve()
                        .bodyToMono(DukesCompoundResponse.class)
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
            throw DukesApiException.apiUnavailable(endpoint, null, e.getCause());
        } catch (PermanentException e) {
            throw DukesApiException.invalidResponse(endpoint, e.getMessage());
        }
    }

    /**
     * Convert HTTP error to appropriate retry exception type.
     * Permanent errors (401, 403): throw PermanentException
     * Transient errors (429, 5xx): throw RetryableException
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
