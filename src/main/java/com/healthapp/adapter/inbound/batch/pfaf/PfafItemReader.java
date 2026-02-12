package com.healthapp.adapter.inbound.batch.pfaf;

import com.healthapp.adapter.outbound.datasource.pfaf.PfafApiClient;
import com.healthapp.adapter.outbound.datasource.pfaf.PfafApiException;
import com.healthapp.adapter.outbound.datasource.pfaf.dto.PfafPlantResponse;
import com.healthapp.adapter.outbound.datasource.pfaf.dto.PfafSearchResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemReader;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Spring Batch ItemReader for PFAF data source.
 * Fetches plants from PFAF API with pagination.
 * Story 1.6: PFAF Source Adapter
 */
@Component
public class PfafItemReader implements ItemReader<PfafPlantResponse> {

    private static final Logger logger = LoggerFactory.getLogger(PfafItemReader.class);

    private static final int PAGE_SIZE = 50;

    private final PfafApiClient apiClient;
    private final AtomicInteger currentPage = new AtomicInteger(1);
    private Iterator<PfafPlantResponse> currentBatch = new ArrayList<PfafPlantResponse>().iterator();
    private boolean exhausted = false;
    private boolean initialized = false;
    private Integer totalPages = null;

    public PfafItemReader(PfafApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @Override
    public PfafPlantResponse read() throws Exception {
        // First call: initialize by fetching first page
        if (!initialized) {
            fetchNextPage();
            initialized = true;
        }

        // If current batch has items, return the next one
        if (currentBatch.hasNext()) {
            return currentBatch.next();
        }

        // If batch is exhausted and we haven't reached the end, fetch next page
        if (!exhausted) {
            fetchNextPage();
            if (currentBatch.hasNext()) {
                return currentBatch.next();
            }
        }

        // No more items available
        return null;
    }

    /**
     * Fetch the next page of plants from the API.
     */
    private void fetchNextPage() throws PfafApiException {
        int pageNumber = currentPage.getAndIncrement();

        logger.info("Fetching PFAF plants: page {}, page size {}", pageNumber, PAGE_SIZE);

        try {
            PfafSearchResponse response = apiClient.searchPlants("", pageNumber, PAGE_SIZE);

            if (response == null || response.getPlants() == null || response.getPlants().isEmpty()) {
                logger.info("PFAF search returned empty result. Reached end of data.");
                exhausted = true;
                currentBatch = new ArrayList<PfafPlantResponse>().iterator();
                return;
            }

            // Store pagination info
            if (totalPages == null) {
                totalPages = response.getTotalPages();
                logger.info("PFAF total pages: {}", totalPages);
            }

            // Set up iterator for current batch
            currentBatch = response.getPlants().iterator();

            logger.debug("Fetched {} plants from PFAF page {}", response.getPlants().size(), pageNumber);

            // Check if this is the last page
            if (pageNumber >= totalPages) {
                exhausted = true;
            }

        } catch (PfafApiException e) {
            logger.error("Failed to fetch PFAF plants page {}: {}", pageNumber, e.getMessage());
            throw e;
        }
    }

    /**
     * Get total pages (set after first API call).
     */
    public Integer getTotalPages() {
        return totalPages;
    }

    /**
     * Get current page number.
     */
    public int getCurrentPage() {
        return currentPage.get();
    }
}
