package com.healthapp.adapter.outbound.datasource.ciqual;

import com.healthapp.adapter.outbound.datasource.ciqual.dto.CiqualFoodRow;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Parser for Ciqual Excel files using Apache POI.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 * AC#1: Téléchargement et Parsing des Données Ciqual OpenData
 */
@Component
public class CiqualExcelParser {

    private static final Logger logger = LoggerFactory.getLogger(CiqualExcelParser.class);

    /**
     * Parse Ciqual Excel file and extract food rows.
     * Expected columns: alim_code, alim_nom_fr, alim_grp_nom_fr, [74 nutrient columns]
     *
     * @param excelFile the Excel file to parse
     * @return list of CiqualFoodRow objects
     * @throws CiqualParsingException if parsing fails with detailed error message
     */
    public List<CiqualFoodRow> parseExcelFile(File excelFile) throws CiqualParsingException {
        logger.info("Parsing Ciqual Excel file: {}", excelFile.getAbsolutePath());
        List<CiqualFoodRow> result = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(excelFile);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0); // First sheet
            if (sheet == null) {
                throw CiqualParsingException.emptyFile(excelFile.getAbsolutePath());
            }

            // Parse header row (row 0)
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw CiqualParsingException.emptyFile(excelFile.getAbsolutePath());
            }
            Map<String, Integer> columnIndices = parseHeaders(headerRow);

            // Validate required columns exist
            validateRequiredColumns(columnIndices);

            logger.info("Found {} columns in Excel file", columnIndices.size());

            // Parse data rows (starting from row 1)
            int totalRows = sheet.getLastRowNum();
            int successfulRows = 0;
            int skippedRows = 0;

            for (int i = 1; i <= totalRows; i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    skippedRows++;
                    continue;
                }

                try {
                    CiqualFoodRow foodRow = parseRow(row, columnIndices);
                    if (foodRow != null && foodRow.getFoodName() != null) {
                        result.add(foodRow);
                        successfulRows++;
                    } else {
                        skippedRows++;
                    }
                } catch (Exception e) {
                    logger.warn("Failed to parse row {}: {}", i, e.getMessage());
                    skippedRows++;
                }
            }

            logger.info("Parsing complete: {} foods parsed, {} rows skipped", successfulRows, skippedRows);

            // Validate we got some data
            if (result.isEmpty()) {
                throw CiqualParsingException.emptyFile(excelFile.getAbsolutePath());
            }

        } catch (CiqualParsingException e) {
            throw e; // Re-throw our custom exceptions
        } catch (Exception e) {
            throw CiqualParsingException.corruptedFile(excelFile.getAbsolutePath(), e);
        }

        return result;
    }

    /**
     * Validate that required columns are present in the Excel file.
     * @throws CiqualParsingException if required columns are missing
     */
    private void validateRequiredColumns(Map<String, Integer> columnIndices) throws CiqualParsingException {
        List<String> missingColumns = new ArrayList<>();

        if (!columnIndices.containsKey("alim_code")) {
            missingColumns.add("alim_code");
        }
        if (!columnIndices.containsKey("alim_nom_fr")) {
            missingColumns.add("alim_nom_fr");
        }

        if (!missingColumns.isEmpty()) {
            throw CiqualParsingException.missingRequiredColumns(missingColumns.toArray(new String[0]));
        }
    }

    /**
     * Parse header row to build column name → index mapping.
     */
    private Map<String, Integer> parseHeaders(Row headerRow) {
        Map<String, Integer> indices = new HashMap<>();

        for (Cell cell : headerRow) {
            String columnName = getCellValueAsString(cell);
            if (columnName != null && !columnName.isEmpty()) {
                indices.put(columnName.trim(), cell.getColumnIndex());
            }
        }

        return indices;
    }

    /**
     * Parse a data row into CiqualFoodRow.
     */
    private CiqualFoodRow parseRow(Row row, Map<String, Integer> columnIndices) {
        CiqualFoodRow foodRow = new CiqualFoodRow();

        // Extract code
        Integer codeColIndex = columnIndices.get("alim_code");
        if (codeColIndex != null) {
            Cell codeCell = row.getCell(codeColIndex);
            foodRow.setCiqualCode(getCellValueAsString(codeCell));
        }

        // Extract name
        Integer nameColIndex = columnIndices.get("alim_nom_fr");
        if (nameColIndex != null) {
            Cell nameCell = row.getCell(nameColIndex);
            foodRow.setFoodName(getCellValueAsString(nameCell));
        }

        // Extract group
        Integer groupColIndex = columnIndices.get("alim_grp_nom_fr");
        if (groupColIndex != null) {
            Cell groupCell = row.getCell(groupColIndex);
            foodRow.setFoodGroup(getCellValueAsString(groupCell));
        }

        // Extract nutrients (columns containing "(")
        Map<String, Double> nutrients = new HashMap<>();
        for (Map.Entry<String, Integer> entry : columnIndices.entrySet()) {
            String columnName = entry.getKey();
            if (columnName.contains("(")) { // Nutrient columns like "Protéines (g)"
                Cell nutrientCell = row.getCell(entry.getValue());
                Double value = getCellValueAsDouble(nutrientCell);
                if (value != null) {
                    nutrients.put(columnName, value);
                }
            }
        }
        foodRow.setNutrientValues(nutrients);

        return foodRow;
    }

    /**
     * Get cell value as string, handling different cell types.
     */
    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return null;
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                // If it's a whole number, return without decimal
                double numValue = cell.getNumericCellValue();
                if (numValue == (long) numValue) {
                    return String.valueOf((long) numValue);
                }
                return String.valueOf(numValue);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return getCellValueAsString(cell.getCachedFormulaResultType(), cell);
            default:
                return null;
        }
    }

    /**
     * Get formula cell result as string.
     */
    private String getCellValueAsString(CellType formulaResultType, Cell cell) {
        if (formulaResultType == CellType.STRING) {
            return cell.getStringCellValue();
        } else if (formulaResultType == CellType.NUMERIC) {
            return String.valueOf(cell.getNumericCellValue());
        }
        return null;
    }

    /**
     * Get cell value as Double, handling different cell types and special values.
     * AC#2: Handle "-" (missing) and "traces" (very small amounts).
     */
    private Double getCellValueAsDouble(Cell cell) {
        if (cell == null) {
            return null;
        }

        switch (cell.getCellType()) {
            case NUMERIC:
                return cell.getNumericCellValue();
            case STRING:
                String value = cell.getStringCellValue().trim();
                if (value.isEmpty() || value.equals("-")) {
                    return null; // Missing value
                }
                if (value.equalsIgnoreCase("traces") || value.equals("tr")) {
                    return 0.0; // Trace amounts
                }
                try {
                    return Double.parseDouble(value);
                } catch (NumberFormatException e) {
                    logger.warn("Cannot parse nutrient value: '{}'", value);
                    return null;
                }
            case FORMULA:
                try {
                    return cell.getNumericCellValue();
                } catch (Exception e) {
                    return null;
                }
            default:
                return null;
        }
    }
}
