package com.healthapp.adapter.inbound.batch.dukes;

import com.healthapp.adapter.outbound.datasource.dukes.DukesApiClient;
import com.healthapp.adapter.outbound.datasource.dukes.DukesApiException;
import com.healthapp.adapter.outbound.datasource.dukes.dto.DukesCompoundResponse;
import com.healthapp.adapter.outbound.datasource.dukes.dto.DukesSearchResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemReader;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Spring Batch ItemReader for Duke's data source.
 * Fetches compounds from Duke's API with pagination.
 * Story 1.6: Duke's Source Adapter
 */
@Component
public class DukesItemReader implements ItemReader<DukesCompoundResponse> {

    private static final Logger logger = LoggerFactory.getLogger(DukesItemReader.class);

    private static final int PAGE_SIZE = 50;

    private final DukesApiClient apiClient;
    private final AtomicInteger currentPage = new AtomicInteger(1);
    private Iterator<DukesCompoundResponse> currentBatch = new ArrayList<DukesCompoundResponse>().iterator();
    private boolean exhausted = false;
    private boolean initialized = false;
    private Integer totalPages = null;

    public DukesItemReader(DukesApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @Override
    public DukesCompoundResponse read() throws Exception {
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
     * Fetch the next page of compounds from the API.
     */
    private void fetchNextPage() throws DukesApiException {
        int pageNumber = currentPage.getAndIncrement();

        logger.info("Fetching Duke's compounds: page {}, page size {}", pageNumber, PAGE_SIZE);

        try {
            DukesSearchResponse response = apiClient.searchCompounds("", pageNumber, PAGE_SIZE);

            if (response == null || response.getCompounds() == null || response.getCompounds().isEmpty()) {
                logger.info("Duke's search returned empty result. Reached end of data.");
                exhausted = true;
                currentBatch = new ArrayList<DukesCompoundResponse>().iterator();
                return;
            }

            // Store pagination info
            if (totalPages == null) {
                totalPages = response.getTotalPages();
                logger.info("Duke's total pages: {}", totalPages);
            }

            // Set up iterator for current batch
            currentBatch = response.getCompounds().iterator();

            logger.debug("Fetched {} compounds from Duke's page {}", response.getCompounds().size(), pageNumber);

            // Check if this is the last page
            if (pageNumber >= totalPages) {
                exhausted = true;
            }

        } catch (DukesApiException e) {
            logger.error("Failed to fetch Duke's compounds page {}: {}", pageNumber, e.getMessage());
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
