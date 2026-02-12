package com.healthapp.config;

import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Ciqual-ANSES OpenData source.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 *
 * CRITICAL DISCOVERY: ANSES does NOT provide an official REST API for Ciqual.
 * Data is only available as OpenData files (Excel/CSV) downloadable from:
 * - https://ciqual.anses.fr/
 * - https://entrepot.recherche.data.gouv.fr/dataset.xhtml?persistentId=doi:10.57745/RDMHWY
 * - https://www.data.gouv.fr/fr/datasets/table-de-composition-nutritionnelle-des-aliments-ciqual/
 */
@Configuration
public class CiqualSourceConfiguration {

    /**
     * URL for downloading the latest Ciqual Excel file.
     * Version: Ciqual 2025 (3,484 foods, 74 constituents)
     *
     * NOTE: This URL may need to be updated when new versions are released.
     * Verify at: https://ciqual.anses.fr/
     */
    public static final String CIQUAL_EXCEL_URL =
        "https://zenodo.org/records/17550133/files/Table%20Ciqual%202025_FR_2025_11_03.xlsx?download=1";

    /**
     * Temporary directory for downloading Ciqual files.
     * Files are stored temporarily during batch job execution.
     */
    public static final String TEMP_DOWNLOAD_DIR = "/tmp/ciqual-data/";

    /**
     * Download timeout in seconds.
     * AC#1: If download fails, job must pass to FAILED with error_log filled.
     */
    public static final int DOWNLOAD_TIMEOUT_SECONDS = 30;

    /**
     * Expected file name after download.
     */
    public static final String DOWNLOADED_FILE_NAME = "ciqual-2025.xlsx";
}
