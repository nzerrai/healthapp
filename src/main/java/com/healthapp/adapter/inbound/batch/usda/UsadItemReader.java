package com.healthapp.adapter.inbound.batch.usda;

import com.healthapp.adapter.outbound.datasource.usda.UsadApiException;
import com.healthapp.adapter.outbound.datasource.usda.UsadFdcApiClient;
import com.healthapp.adapter.outbound.datasource.usda.dto.UsadFoodResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemStreamException;
import org.springframework.batch.item.ItemStreamReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Spring Batch ItemReader for USDA FoodData Central.
 * Makes paginated API calls to FDC API, returns foods one by one.
 * Story 1.4: USDA FoodData Central Source Adapter - AC#1, AC#2
 */
@Component
public class UsadItemReader implements ItemStreamReader<UsadFoodResponse> {

    private static final Logger logger = LoggerFactory.getLogger(UsadItemReader.class);

    private final UsadFdcApiClient apiClient;

    @Value("${usda.batch.data-type:Foundation}")
    private String dataType;  // Default: Foundation Foods

    @Value("${usda.batch.page-size:200}")
    private int pageSize;  // FDC API max: 200 per page

    private List<UsadFoodResponse> currentPageData;
    private int currentPageNumber = 1;
    private int currentIndex = 0;
    private int totalRead = 0;
    private boolean hasMorePages = true;
    private boolean initialized = false;

    public UsadItemReader(UsadFdcApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Read next USDA food from API.
     * Fetches pages on demand, respects rate limits via API client.
     */
    @Override
    public UsadFoodResponse read() throws Exception {
        // Load first page on initialization
        if (!initialized) {
            logger.info("Initializing USDA ItemReader: data type '{}', page size {}", dataType, pageSize);
            loadNextPage();
            initialized = true;
        }

        // If we've consumed current page, load next page
        while (currentPageData == null || currentIndex >= currentPageData.size()) {
            if (!hasMorePages) {
                logger.info("Finished reading all USDA foods: {} total items", totalRead);
                return null; // End of data
            }

            loadNextPage();

            // If page is empty, no more data
            if (currentPageData == null || currentPageData.isEmpty()) {
                logger.info("No more USDA foods available (empty page)");
                hasMorePages = false;
                return null;
            }
        }

        // Return next food from current page
        UsadFoodResponse food = currentPageData.get(currentIndex);
        currentIndex++;
        totalRead++;

        if (totalRead % 500 == 0) {
            logger.info("Read progress: {} USDA foods processed", totalRead);
        }

        return food;
    }

    /**
     * Load next page of foods from USDA API.
     */
    private void loadNextPage() throws UsadApiException {
        logger.debug("Fetching USDA page {}, page size {}", currentPageNumber, pageSize);

        try {
            // Search for foods with Foundation data type
            List<UsadFoodResponse> foods = apiClient.searchFoods(
                "", // Empty query = all foods
                dataType,
                currentPageNumber,
                pageSize
            );

            currentPageData = foods != null ? foods : new ArrayList<>();
            currentIndex = 0;
            currentPageNumber++;

            // Check if this was the last page (fewer items than pageSize)
            if (currentPageData.size() < pageSize) {
                hasMorePages = false;
                logger.info("Last page reached: {} foods on page {}", currentPageData.size(), currentPageNumber - 1);
            }

            logger.debug("Loaded page with {} foods", currentPageData.size());

        } catch (UsadApiException e) {
            logger.error("Failed to fetch USDA page {}: {}", currentPageNumber, e.getMessage());
            throw e;
        }
    }

    /**
     * ItemStreamReader: Open stream and reset state for new job execution.
     */
    @Override
    public void open(ExecutionContext executionContext) throws ItemStreamException {
        logger.info("Opening USDA ItemReader (data type: {})", dataType);

        // Reset state
        currentPageData = null;
        currentPageNumber = 1;
        currentIndex = 0;
        totalRead = 0;
        hasMorePages = true;
        initialized = false;

        // Restore state if restarting from previous execution
        if (executionContext.containsKey("usda.currentPageNumber")) {
            currentPageNumber = executionContext.getInt("usda.currentPageNumber");
            totalRead = executionContext.getInt("usda.totalRead");
            logger.info("Resuming from page {}, {} items already read", currentPageNumber, totalRead);
        }
    }

    /**
     * ItemStreamReader: Update execution context (for restart capability).
     */
    @Override
    public void update(ExecutionContext executionContext) throws ItemStreamException {
        executionContext.putInt("usda.currentPageNumber", currentPageNumber);
        executionContext.putInt("usda.totalRead", totalRead);
    }

    /**
     * ItemStreamReader: Close stream and release resources.
     */
    @Override
    public void close() throws ItemStreamException {
        logger.info("Closing USDA ItemReader: {} total foods read", totalRead);
        currentPageData = null;
    }

    // Getters for testing/metrics
    public int getTotalRead() {
        return totalRead;
    }

    public int getCurrentPageNumber() {
        return currentPageNumber;
    }
}
