package com.healthapp.integration;

import com.healthapp.config.CiqualSourceConfiguration;
import com.healthapp.domain.model.ExtractionJob;
import com.healthapp.domain.model.ExtractionStatus;
import com.healthapp.domain.port.outbound.ExtractionJobRepository;
import com.healthapp.domain.port.outbound.FoodRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static java.util.concurrent.TimeUnit.SECONDS;

/**
 * Integration test for Ciqual Adapter end-to-end flow.
 * Story 1.3: CIQUAL-ANSES Source Adapter - Task 22
 * AC#7: 4 tests d'intégration passent avec Testcontainers
 *
 * Tests full extraction flow: Excel file → parsing → domain mapping → persistence
 */
@SpringBootTest
@Testcontainers
class CiqualAdapterIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
        .withDatabaseName("healthapp_test")
        .withUsername("test")
        .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Map<String, Job> jobs;

    @Autowired
    private ExtractionJobRepository extractionJobRepository;

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Create a test Excel file with 100 foods before each test.
     * File is placed in the location expected by CiqualFileDownloader.
     */
    @BeforeEach
    void setUp() throws IOException {
        // Create download directory
        Path downloadDir = Paths.get(CiqualSourceConfiguration.TEMP_DOWNLOAD_DIR);
        if (!Files.exists(downloadDir)) {
            Files.createDirectories(downloadDir);
        }

        // Create test Excel file with 100 foods
        File testFile = new File(
            CiqualSourceConfiguration.TEMP_DOWNLOAD_DIR +
            CiqualSourceConfiguration.DOWNLOADED_FILE_NAME
        );
        createTestExcelFileWith100Foods(testFile);
    }

    @Test
    void shouldExtract100FoodsFromExcelFile() throws Exception {
        // Given: Test Excel file with 100 foods created in setUp()
        Job ciqualJob = jobs.get("ciqualIngestionJob");
        assertThat(ciqualJob).isNotNull();

        // Debug: Check if nutrients are seeded
        Long nutrientCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM nutrients", Long.class);
        System.out.println("=== NUTRIENTS IN DB: " + nutrientCount + " ===");

        JobParameters parameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .addString("source", "CIQUAL")
            .toJobParameters();

        // When: Execute Ciqual ingestion job
        JobExecution execution = jobLauncher.run(ciqualJob, parameters);

        // Wait for job to complete
        await().atMost(30, SECONDS)
            .until(() -> execution.getStatus().isUnsuccessful() || !execution.isRunning());

        // Debug: Print job execution details
        System.out.println("=== JOB EXECUTION DETAILS ===");
        System.out.println("Status: " + execution.getStatus());
        System.out.println("Exit Status: " + execution.getExitStatus());
        if (!execution.getAllFailureExceptions().isEmpty()) {
            System.out.println("Failures:");
            execution.getAllFailureExceptions().forEach(ex -> ex.printStackTrace());
        }
        System.out.println("=============================");

        // Then: Job completed successfully
        assertThat(execution.getStatus().name()).isEqualTo("COMPLETED");

        // Debug: Check step execution metrics
        execution.getStepExecutions().forEach(stepExecution -> {
            System.out.println("=== STEP METRICS ===");
            System.out.println("Read count: " + stepExecution.getReadCount());
            System.out.println("Write count: " + stepExecution.getWriteCount());
            System.out.println("Skip count: " + stepExecution.getSkipCount());
            System.out.println("====================");
        });

        // Then: 100 foods inserted in foods table
        Long foodCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM foods WHERE source = 'CIQUAL'",
            Long.class
        );
        System.out.println("=== Foods in DB: " + foodCount + " ===");
        assertThat(foodCount).isEqualTo(100L);
    }

    @Test
    void shouldPersistNutrientsForExtractedFoods() throws Exception {
        // Given: Test Excel file with 100 foods
        Job ciqualJob = jobs.get("ciqualIngestionJob");

        JobParameters parameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .addString("source", "CIQUAL")
            .toJobParameters();

        // When: Execute job
        JobExecution execution = jobLauncher.run(ciqualJob, parameters);

        await().atMost(30, SECONDS)
            .until(() -> execution.getStatus().isUnsuccessful() || !execution.isRunning());

        // Then: At least 95 foods have nutrients (some may have missing nutrients)
        Long foodsWithNutrients = jdbcTemplate.queryForObject(
            "SELECT COUNT(DISTINCT food_id) FROM food_nutrients " +
            "WHERE food_id IN (SELECT id FROM foods WHERE source = 'CIQUAL')",
            Long.class
        );
        assertThat(foodsWithNutrients).isGreaterThanOrEqualTo(95L);

        // Then: Each food with nutrients has at least 3 nutrient values
        Long minNutrientsPerFood = jdbcTemplate.queryForObject(
            "SELECT MIN(nutrient_count) FROM (" +
            "  SELECT food_id, COUNT(*) as nutrient_count " +
            "  FROM food_nutrients " +
            "  WHERE food_id IN (SELECT id FROM foods WHERE source = 'CIQUAL') " +
            "  GROUP BY food_id" +
            ") AS counts",
            Long.class
        );
        assertThat(minNutrientsPerFood).isGreaterThanOrEqualTo(3L);
    }

    @Test
    void shouldLogExtractionJobInDatabase() throws Exception {
        // Given: Ciqual job
        Job ciqualJob = jobs.get("ciqualIngestionJob");

        JobParameters parameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .addString("source", "CIQUAL")
            .toJobParameters();

        // When: Execute job
        JobExecution execution = jobLauncher.run(ciqualJob, parameters);

        await().atMost(30, SECONDS)
            .until(() -> execution.getStatus().isUnsuccessful() || !execution.isRunning());

        // Then: extraction_jobs table has a record
        Long extractionJobId = execution.getExecutionContext()
            .getLong("extractionJobId", -1L);
        assertThat(extractionJobId).isNotEqualTo(-1L);

        ExtractionJob extractionJob = extractionJobRepository.findById(extractionJobId)
            .orElseThrow();

        // Verify extraction job details
        assertThat(extractionJob.getSource()).isEqualTo("CIQUAL");
        assertThat(extractionJob.getStatus()).isEqualTo(ExtractionStatus.COMPLETED);
        assertThat(extractionJob.getStartTime()).isNotNull();
        assertThat(extractionJob.getEndTime()).isNotNull();
        assertThat(extractionJob.getRecordsProcessed()).isEqualTo(100L);
    }

    @Test
    void shouldMapCiqualMetadataCorrectly() throws Exception {
        // Given: Ciqual job
        Job ciqualJob = jobs.get("ciqualIngestionJob");

        JobParameters parameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .addString("source", "CIQUAL")
            .toJobParameters();

        // When: Execute job
        JobExecution execution = jobLauncher.run(ciqualJob, parameters);

        await().atMost(30, SECONDS)
            .until(() -> execution.getStatus().isUnsuccessful() || !execution.isRunning());

        // Then: Verify first food has correct metadata using JDBC (avoid lazy loading issues)
        var metadataList = jdbcTemplate.query(
            "SELECT metadata FROM foods WHERE source = 'CIQUAL' LIMIT 1",
            (rs, rowNum) -> rs.getString("metadata")
        );

        assertThat(metadataList).isNotEmpty();
        String metadataJson = metadataList.get(0);

        // Verify metadata contains expected keys
        assertThat(metadataJson).contains("ciqual_code");
        assertThat(metadataJson).contains("ciqual_group");
        assertThat(metadataJson).contains("version");
        assertThat(metadataJson).contains("2025");
    }

    /**
     * Create a realistic test Excel file with 100 foods.
     * Includes nutrients with proper Ciqual structure.
     */
    private void createTestExcelFileWith100Foods(File excelFile) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(excelFile)) {

            Sheet sheet = workbook.createSheet("Ciqual");

            // Header row with Ciqual column names
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("alim_code");
            headerRow.createCell(1).setCellValue("alim_nom_fr");
            headerRow.createCell(2).setCellValue("alim_grp_nom_fr");
            headerRow.createCell(3).setCellValue("Protéines (g)");
            headerRow.createCell(4).setCellValue("Lipides (g)");
            headerRow.createCell(5).setCellValue("Glucides (g)");
            headerRow.createCell(6).setCellValue("Energie (kcal)");

            // Generate 100 food rows
            String[] foodGroups = {"fruits", "légumes", "viandes", "poissons", "céréales"};
            String[] foodBases = {"Pomme", "Banane", "Carotte", "Tomate", "Poulet",
                                   "Saumon", "Riz", "Pâtes", "Pain", "Laitue"};

            for (int i = 1; i <= 100; i++) {
                Row row = sheet.createRow(i);

                // Ciqual code: 5-digit
                String ciqualCode = String.format("%05d", 10000 + i);
                row.createCell(0).setCellValue(ciqualCode);

                // Food name: base + variation (no # character - validation doesn't allow it)
                String foodName = foodBases[(i - 1) % foodBases.length] + " variete " + i;
                row.createCell(1).setCellValue(foodName);

                // Food group
                String foodGroup = foodGroups[(i - 1) % foodGroups.length];
                row.createCell(2).setCellValue(foodGroup);

                // Nutrients (vary slightly for each food)
                double protein = 0.5 + (i % 20) * 0.5;  // 0.5 to 10.0
                double fat = 0.2 + (i % 15) * 0.3;       // 0.2 to 4.7
                double carbs = 5.0 + (i % 30) * 1.0;     // 5.0 to 35.0
                double energy = (protein * 4) + (fat * 9) + (carbs * 4);

                row.createCell(3).setCellValue(protein);
                row.createCell(4).setCellValue(fat);
                row.createCell(5).setCellValue(carbs);
                row.createCell(6).setCellValue(energy);
            }

            workbook.write(fos);
        }
    }
}
