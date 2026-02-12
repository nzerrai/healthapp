package com.healthapp.adapter.inbound.batch.ciqual;

import com.healthapp.adapter.outbound.datasource.ciqual.CiqualExcelParser;
import com.healthapp.adapter.outbound.datasource.ciqual.CiqualFileDownloader;
import com.healthapp.adapter.outbound.datasource.ciqual.dto.CiqualFoodRow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemStreamException;
import org.springframework.batch.item.ItemStreamReader;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;

/**
 * Spring Batch ItemReader for Ciqual data source.
 * Downloads and parses Ciqual Excel file, returns rows one by one.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 * AC#1: Téléchargement et Parsing des Données Ciqual OpenData
 *
 * Implements ItemStreamReader to properly reset state between job executions.
 */
@Component
public class CiqualItemReader implements ItemStreamReader<CiqualFoodRow> {

    private static final Logger logger = LoggerFactory.getLogger(CiqualItemReader.class);

    private final CiqualFileDownloader downloader;
    private final CiqualExcelParser parser;

    private List<CiqualFoodRow> ciqualData;
    private int currentIndex = 0;
    private boolean initialized = false;

    public CiqualItemReader(CiqualFileDownloader downloader, CiqualExcelParser parser) {
        this.downloader = downloader;
        this.parser = parser;
    }

    /**
     * Read next Ciqual food row.
     * Spring Batch convention: return null when no more items.
     * Downloads and parses Excel file only once (on first call).
     */
    @Override
    public CiqualFoodRow read() throws Exception {
        // Initialize on first call: download and parse file
        if (!initialized) {
            logger.info("Initializing Ciqual ItemReader: downloading and parsing Excel file");
            File excelFile = downloader.downloadLatestFile();
            ciqualData = parser.parseExcelFile(excelFile);
            initialized = true;
            logger.info("Ciqual data loaded: {} foods ready for processing", ciqualData.size());
        }

        // Return rows one by one
        if (currentIndex < ciqualData.size()) {
            CiqualFoodRow row = ciqualData.get(currentIndex);
            currentIndex++;

            if (currentIndex % 500 == 0) {
                logger.debug("Read progress: {}/{} foods", currentIndex, ciqualData.size());
            }

            return row;
        }

        // End of data: return null (Spring Batch convention)
        logger.info("Finished reading all {} Ciqual foods", ciqualData.size());
        return null;
    }

    /**
     * ItemStreamReader: Open stream and reset state for new job execution.
     * Called at the beginning of each step execution.
     */
    @Override
    public void open(ExecutionContext executionContext) throws ItemStreamException {
        // Reset state for new job execution
        this.ciqualData = null;
        this.currentIndex = 0;
        this.initialized = false;
        logger.debug("CiqualItemReader opened - state reset for new execution");
    }

    /**
     * ItemStreamReader: Update execution context with current state.
     * Called periodically during chunk processing for restart capability.
     */
    @Override
    public void update(ExecutionContext executionContext) throws ItemStreamException {
        // Save current index for restart capability
        executionContext.putInt("currentIndex", currentIndex);
    }

    /**
     * ItemStreamReader: Close stream and release resources.
     * Called at the end of step execution.
     */
    @Override
    public void close() throws ItemStreamException {
        // Clean up resources
        this.ciqualData = null;
        logger.debug("CiqualItemReader closed - resources released");
    }
}
