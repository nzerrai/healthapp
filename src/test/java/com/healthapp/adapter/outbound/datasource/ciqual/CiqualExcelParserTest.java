package com.healthapp.adapter.outbound.datasource.ciqual;

import com.healthapp.adapter.outbound.datasource.ciqual.dto.CiqualFoodRow;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit test for CiqualExcelParser.
 * Story 1.3: CIQUAL-ANSES Source Adapter - Task 20
 * AC#6: 5 unit tests passent (sans contexte Spring)
 */
class CiqualExcelParserTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldParseValidExcelFile() throws IOException {
        // Given: Create a small test Excel file
        File testExcel = createTestExcelFile();

        // When: Parse the Excel file
        CiqualExcelParser parser = new CiqualExcelParser();
        List<CiqualFoodRow> foods = parser.parseExcelFile(testExcel);

        // Then: 5 foods are parsed correctly
        assertThat(foods).hasSize(5);

        // Verify first food
        CiqualFoodRow pomme = foods.get(0);
        assertThat(pomme.getCiqualCode()).isEqualTo("25005");
        assertThat(pomme.getFoodName()).isEqualTo("Pomme, crue");
        assertThat(pomme.getFoodGroup()).isEqualTo("fruits");
        assertThat(pomme.getNutrientValues()).isNotEmpty();
        assertThat(pomme.getNutrientValues().get("Protéines (g)")).isEqualTo(0.3);
        assertThat(pomme.getNutrientValues().get("Lipides (g)")).isEqualTo(0.4);
        assertThat(pomme.getNutrientValues().get("Glucides (g)")).isEqualTo(13.8);

        // Verify second food
        CiqualFoodRow banane = foods.get(1);
        assertThat(banane.getCiqualCode()).isEqualTo("13001");
        assertThat(banane.getFoodName()).isEqualTo("Banane, crue");
        assertThat(banane.getNutrientValues().get("Protéines (g)")).isEqualTo(1.1);

        // Verify handling of missing values (-)
        CiqualFoodRow foodWithMissing = foods.get(2);
        assertThat(foodWithMissing.getNutrientValues()).doesNotContainKey("Lipides (g)"); // null value not included

        // Verify handling of traces
        CiqualFoodRow foodWithTraces = foods.get(3);
        assertThat(foodWithTraces.getNutrientValues().get("Lipides (g)")).isEqualTo(0.0); // traces → 0.0
    }

    /**
     * Create a minimal test Excel file with Ciqual structure.
     */
    private File createTestExcelFile() throws IOException {
        File excelFile = tempDir.resolve("ciqual-test.xlsx").toFile();

        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(excelFile)) {

            Sheet sheet = workbook.createSheet("Ciqual");

            // Header row
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("alim_code");
            headerRow.createCell(1).setCellValue("alim_nom_fr");
            headerRow.createCell(2).setCellValue("alim_grp_nom_fr");
            headerRow.createCell(3).setCellValue("Protéines (g)");
            headerRow.createCell(4).setCellValue("Lipides (g)");
            headerRow.createCell(5).setCellValue("Glucides (g)");

            // Data rows
            createDataRow(sheet, 1, "25005", "Pomme, crue", "fruits", 0.3, 0.4, 13.8);
            createDataRow(sheet, 2, "13001", "Banane, crue", "fruits", 1.1, 0.2, 21.2);
            createDataRowWithMissing(sheet, 3, "10001", "Tomate", "légumes", 0.9);
            createDataRowWithTraces(sheet, 4, "20001", "Laitue", "légumes", 1.4, "traces", 2.9);
            createDataRow(sheet, 5, "30001", "Carotte", "légumes", 0.8, 0.2, 7.0);

            workbook.write(fos);
        }

        return excelFile;
    }

    private void createDataRow(Sheet sheet, int rowNum, String code, String name, String group,
                                double protein, double fat, double carbs) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(code);
        row.createCell(1).setCellValue(name);
        row.createCell(2).setCellValue(group);
        row.createCell(3).setCellValue(protein);
        row.createCell(4).setCellValue(fat);
        row.createCell(5).setCellValue(carbs);
    }

    private void createDataRowWithMissing(Sheet sheet, int rowNum, String code, String name, String group, double protein) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(code);
        row.createCell(1).setCellValue(name);
        row.createCell(2).setCellValue(group);
        row.createCell(3).setCellValue(protein);
        row.createCell(4).setCellValue("-"); // Missing value
        row.createCell(5).setCellValue(2.9);
    }

    private void createDataRowWithTraces(Sheet sheet, int rowNum, String code, String name, String group,
                                          double protein, String fatValue, double carbs) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(code);
        row.createCell(1).setCellValue(name);
        row.createCell(2).setCellValue(group);
        row.createCell(3).setCellValue(protein);
        row.createCell(4).setCellValue(fatValue); // "traces"
        row.createCell(5).setCellValue(carbs);
    }
}
