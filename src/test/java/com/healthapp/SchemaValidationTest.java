package com.healthapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SchemaValidationTest extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateTablesWithCorrectColumns() {
        // Verify foods table exists with correct columns
        List<Map<String, Object>> foodsColumns = jdbcTemplate.queryForList(
                "SELECT column_name, data_type FROM information_schema.columns " +
                        "WHERE table_name = 'foods' ORDER BY ordinal_position"
        );

        assertThat(foodsColumns).isNotEmpty();
        assertThat(foodsColumns).extracting(m -> m.get("column_name"))
                .contains("id", "name", "source", "extraction_date", "metadata");

        // Verify metadata column is jsonb type
        Map<String, Object> metadataColumn = foodsColumns.stream()
                .filter(m -> "metadata".equals(m.get("column_name")))
                .findFirst()
                .orElseThrow();
        assertThat(metadataColumn.get("data_type")).isEqualTo("jsonb");

        // Verify extraction_jobs table exists with correct columns
        List<Map<String, Object>> jobsColumns = jdbcTemplate.queryForList(
                "SELECT column_name, data_type FROM information_schema.columns " +
                        "WHERE table_name = 'extraction_jobs' ORDER BY ordinal_position"
        );

        assertThat(jobsColumns).isNotEmpty();
        assertThat(jobsColumns).extracting(m -> m.get("column_name"))
                .contains("id", "source", "status", "start_time", "end_time", "error_log", "version");
    }

    @Test
    void shouldHaveCorrectIndexes() {
        // Verify foods indexes
        List<Map<String, Object>> foodsIndexes = jdbcTemplate.queryForList(
                "SELECT indexname FROM pg_indexes WHERE tablename = 'foods'"
        );

        assertThat(foodsIndexes).extracting(m -> m.get("indexname"))
                .contains("idx_foods_source", "idx_foods_extraction_date");

        // Verify extraction_jobs indexes
        List<Map<String, Object>> jobsIndexes = jdbcTemplate.queryForList(
                "SELECT indexname FROM pg_indexes WHERE tablename = 'extraction_jobs'"
        );

        assertThat(jobsIndexes).extracting(m -> m.get("indexname"))
                .contains("idx_extraction_jobs_source", "idx_extraction_jobs_status");
    }
}
