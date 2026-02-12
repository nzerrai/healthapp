package com.healthapp.adapter.outbound.datasource.ciqual;

import java.io.IOException;

/**
 * Custom exception for Ciqual Excel parsing failures.
 * Provides detailed, actionable error messages.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 */
public class CiqualParsingException extends IOException {

    public CiqualParsingException(String message) {
        super(message);
    }

    public CiqualParsingException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Exception for missing required columns in Excel file.
     */
    public static CiqualParsingException missingRequiredColumns(String... missingColumns) {
        return new CiqualParsingException(
            String.format("Excel file missing required columns: %s. " +
                "Expected Ciqual format with 'alim_code', 'alim_nom_fr' columns.",
                String.join(", ", missingColumns))
        );
    }

    /**
     * Exception for corrupted Excel file.
     */
    public static CiqualParsingException corruptedFile(String filePath, Throwable cause) {
        return new CiqualParsingException(
            String.format("Excel file appears corrupted or invalid: %s. " +
                "Please re-download from https://ciqual.anses.fr/", filePath),
            cause
        );
    }

    /**
     * Exception for empty Excel file.
     */
    public static CiqualParsingException emptyFile(String filePath) {
        return new CiqualParsingException(
            String.format("Excel file is empty or has no data rows: %s", filePath)
        );
    }
}
