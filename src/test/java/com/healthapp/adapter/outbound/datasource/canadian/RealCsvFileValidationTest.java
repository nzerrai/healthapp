package com.healthapp.adapter.outbound.datasource.canadian;

import com.healthapp.adapter.outbound.datasource.canadian.dto.CofidFoodResponse;
import com.healthapp.adapter.outbound.datasource.canadian.reader.CofidFoodItemReader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.core.io.ClassPathResource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Real CSV file validation tests for CoFID adapter.
 * Story 1.5: CNF & CoFID Adapters - AC#1
 *
 * Validates:
 * - CSV file reading functionality
 * - Real data parsing and transformation
 * - Wildcard value handling
 * - Energy coverage validation (AC#3)
 */
@DisplayName("Real CSV File Validation Tests")
class RealCsvFileValidationTest {

    private CofidFoodItemReader itemReader;
    private FlatFileItemReader<CofidFoodResponse> reader;

    @BeforeEach
    void setUp() {
        // Initialize the CSV reader
        itemReader = new CofidFoodItemReader(new com.healthapp.adapter.outbound.datasource.canadian.mapper.CofidNutrientMapper());

        // Load test CSV file
        ClassPathResource csvResource = new ClassPathResource("test-cofid-data.csv");
        reader = itemReader.createReader(csvResource);
    }

    // ===== CSV Reading Tests =====

    @Test
    @DisplayName("Should read CSV file successfully")
    void testCsvFileReading() throws Exception {
        // Arrange
        reader.open(new org.springframework.batch.item.ExecutionContext());

        // Act - Read all records
        List<CofidFoodResponse> foods = new ArrayList<>();
        CofidFoodResponse food;
        while ((food = reader.read()) != null) {
            foods.add(food);
        }

        // Assert
        assertEquals(20, foods.size(), "Should read 20 foods from CSV");
        assertFalse(foods.isEmpty(), "Foods list should not be empty");

        // Verify first food (Apples)
        CofidFoodResponse firstFood = foods.get(0);
        assertEquals("A001", firstFood.getFoodCode());
        assertEquals("Apples (eating raw)", firstFood.getFoodName());
        assertEquals(52.0, firstFood.getEnergyKcal());
        assertEquals(0.3, firstFood.getProtein());
        assertEquals("A", firstFood.getDataQuality());

        reader.close();
    }

    @Test
    @DisplayName("Should parse energy values correctly")
    void testEnergyParsing() throws Exception {
        // Arrange
        reader.open(new org.springframework.batch.item.ExecutionContext());

        // Act - Count foods with energy
        List<CofidFoodResponse> foods = readAllFoods();
        int foodsWithEnergy = 0;
        for (CofidFoodResponse food : foods) {
            if (food.getEnergyKcal() != null && food.getEnergyKcal() > 0) {
                foodsWithEnergy++;
            }
        }

        // Assert - All 20 should have energy (AC#3 validation)
        assertEquals(20, foodsWithEnergy, "All foods should have energy values");
        double energyPercentage = (foodsWithEnergy * 100.0) / foods.size();
        assertTrue(energyPercentage >= 90.0, "Should have ≥90% energy coverage");

        reader.close();
    }

    @Test
    @DisplayName("Should handle wildcard values (N, *) correctly")
    void testWildcardHandling() throws Exception {
        // Arrange
        reader.open(new org.springframework.batch.item.ExecutionContext());

        // Act - Read all foods
        List<CofidFoodResponse> foods = readAllFoods();

        // Assert - Verify wildcard values are handled
        // Apples: vitaminD = "N", should be parsed as null
        CofidFoodResponse apples = foods.stream()
                .filter(f -> f.getFoodCode().equals("A001"))
                .findFirst()
                .orElse(null);
        assertNotNull(apples);
        assertNull(apples.getVitaminD(), "Wildcard 'N' should be null");

        // Chicken: vitaminD = "*", should be parsed as null
        CofidFoodResponse chicken = foods.stream()
                .filter(f -> f.getFoodCode().equals("B001"))
                .findFirst()
                .orElse(null);
        assertNotNull(chicken);
        assertNull(chicken.getVitaminD(), "Wildcard '*' should be null");

        reader.close();
    }

    @Test
    @DisplayName("Should correctly parse numeric nutrient values")
    void testNumericParsing() throws Exception {
        // Arrange
        reader.open(new org.springframework.batch.item.ExecutionContext());

        // Act - Read all foods and validate numeric values
        List<CofidFoodResponse> foods = readAllFoods();

        // Assert - Check specific foods
        CofidFoodResponse egg = foods.stream()
                .filter(f -> f.getFoodCode().equals("G001"))
                .findFirst()
                .orElse(null);
        assertNotNull(egg);
        assertEquals(155.0, egg.getEnergyKcal());
        assertEquals(13.0, egg.getProtein());
        assertEquals(11.0, egg.getFat());
        assertEquals(1.1, egg.getCarbohydrate());
        assertEquals(140.0, egg.getVitaminA());

        reader.close();
    }

    @Test
    @DisplayName("Should correctly identify data quality grades")
    void testDataQualityGrades() throws Exception {
        // Arrange
        reader.open(new org.springframework.batch.item.ExecutionContext());

        // Act - Read all foods and categorize by quality
        List<CofidFoodResponse> foods = readAllFoods();

        long gradeA = foods.stream().filter(f -> "A".equals(f.getDataQuality())).count();
        long gradeB = foods.stream().filter(f -> "B".equals(f.getDataQuality())).count();
        long gradeC = foods.stream().filter(f -> "C".equals(f.getDataQuality())).count();

        // Assert
        assertEquals(14, gradeA, "Should have 14 grade A foods");
        assertEquals(6, gradeB, "Should have 6 grade B foods");
        assertEquals(0, gradeC, "Should have 0 grade C foods");

        reader.close();
    }

    @Test
    @DisplayName("AC#3: Should have ≥90% foods with complete essential data")
    void testAc3DataCompletion() throws Exception {
        // Arrange
        reader.open(new org.springframework.batch.item.ExecutionContext());

        // Act - Count foods with all essential fields
        List<CofidFoodResponse> foods = readAllFoods();

        int completeFoods = 0;
        for (CofidFoodResponse food : foods) {
            // Essential fields for AC#3
            if (food.getFoodCode() != null && !food.getFoodCode().isEmpty() &&
                food.getFoodName() != null && !food.getFoodName().isEmpty() &&
                food.getEnergyKcal() != null && food.getEnergyKcal() > 0) {
                completeFoods++;
            }
        }

        // Assert
        double completionPercentage = (completeFoods * 100.0) / foods.size();
        assertEquals(100.0, completionPercentage, "Should have 100% complete essential data");
        assertTrue(completionPercentage >= 90.0, "AC#3: Should have ≥90% complete data");

        reader.close();
    }

    @Test
    @DisplayName("Should detect duplicate candidates (Apples variants)")
    void testDuplicateCandidateDetection() throws Exception {
        // Arrange
        reader.open(new org.springframework.batch.item.ExecutionContext());
        List<CofidFoodResponse> foods = readAllFoods();

        // Act - Find Apples variants
        List<CofidFoodResponse> appleVariants = foods.stream()
                .filter(f -> f.getFoodName().contains("Apples"))
                .toList();

        // Assert
        assertEquals(2, appleVariants.size(), "Should find 2 Apples variants");

        CofidFoodResponse apples1 = appleVariants.get(0);
        CofidFoodResponse apples2 = appleVariants.get(1);
        assertEquals("A001", apples1.getFoodCode());
        assertEquals("A002", apples2.getFoodCode());
        assertTrue(apples1.getFoodName().contains("eating"));
        assertTrue(apples2.getFoodName().contains("cooking"));

        reader.close();
    }

    @Test
    @DisplayName("Should detect chicken variant candidates for dedup")
    void testChickenVariantDetection() throws Exception {
        // Arrange
        reader.open(new org.springframework.batch.item.ExecutionContext());
        List<CofidFoodResponse> foods = readAllFoods();

        // Act - Find Chicken variants
        List<CofidFoodResponse> chickenVariants = foods.stream()
                .filter(f -> f.getFoodName().contains("Chicken"))
                .toList();

        // Assert
        assertEquals(2, chickenVariants.size(), "Should find 2 Chicken variants");

        CofidFoodResponse breast = chickenVariants.stream()
                .filter(f -> f.getFoodName().contains("breast"))
                .findFirst()
                .orElse(null);
        assertNotNull(breast);
        assertEquals(165.0, breast.getEnergyKcal());
        assertEquals(31.0, breast.getProtein());

        reader.close();
    }

    @Test
    @DisplayName("Should preserve micronutrient data across all foods")
    void testMicronutrientCoverage() throws Exception {
        // Arrange
        reader.open(new org.springframework.batch.item.ExecutionContext());
        List<CofidFoodResponse> foods = readAllFoods();

        // Act - Count foods with micronutrient data
        int foodsWithVitaminA = (int) foods.stream()
                .filter(f -> f.getVitaminA() != null && f.getVitaminA() > 0)
                .count();

        int foodsWithVitaminC = (int) foods.stream()
                .filter(f -> f.getVitaminC() != null && f.getVitaminC() > 0)
                .count();

        int foodsWithCalcium = (int) foods.stream()
                .filter(f -> f.getCalcium() != null && f.getCalcium() > 0)
                .count();

        // Assert - Should have reasonable coverage
        double vitaminACoverage = (foodsWithVitaminA * 100.0) / foods.size();
        double vitaminCCoverage = (foodsWithVitaminC * 100.0) / foods.size();
        double calciumCoverage = (foodsWithCalcium * 100.0) / foods.size();

        assertTrue(vitaminACoverage > 30.0, "Should have >30% Vitamin A coverage: " + vitaminACoverage);
        assertTrue(vitaminCCoverage > 10.0, "Should have >10% Vitamin C coverage: " + vitaminCCoverage);
        assertTrue(calciumCoverage > 30.0, "Should have >30% Calcium coverage: " + calciumCoverage);

        reader.close();
    }

    @Test
    @DisplayName("Should handle large CSV batch processing")
    void testBatchProcessingPerformance() throws Exception {
        // Arrange
        reader.open(new org.springframework.batch.item.ExecutionContext());

        // Act - Process all foods
        long startTime = System.currentTimeMillis();
        List<CofidFoodResponse> foods = readAllFoods();
        long endTime = System.currentTimeMillis();

        // Assert
        assertFalse(foods.isEmpty());
        long processingTime = endTime - startTime;
        assertTrue(processingTime < 1000, "Should process 20 foods in <1 second");

        reader.close();
    }

    // ===== Helper Methods =====

    private List<CofidFoodResponse> readAllFoods() throws Exception {
        List<CofidFoodResponse> foods = new ArrayList<>();
        CofidFoodResponse food;
        while ((food = reader.read()) != null) {
            foods.add(food);
        }
        return foods;
    }
}
