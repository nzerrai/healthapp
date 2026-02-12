package com.healthapp;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

class FlywayMigrationTest extends AbstractIntegrationTest {

    @Autowired
    private Flyway flyway;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldApplySchemaSuccessfully() {
        // When
        var info = flyway.info();
        var migrations = info.all();

        // Then
        assertThat(migrations).isNotEmpty();
        assertThat(migrations[0].getDescription()).isEqualTo("Initial schema");
        assertThat(migrations[0].getState().isApplied()).isTrue();
    }

    @Test
    void shouldCreateAllRequiredTables() {
        // When
        Integer foodsTableExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'foods'",
                Integer.class
        );

        Integer jobsTableExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'extraction_jobs'",
                Integer.class
        );

        // Then
        assertThat(foodsTableExists).isEqualTo(1);
        assertThat(jobsTableExists).isEqualTo(1);
    }

    @Test
    void shouldCreateFlywaySchemaHistoryTable() {
        // When
        Integer flywayTableExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'flyway_schema_history'",
                Integer.class
        );

        // Then
        assertThat(flywayTableExists).isEqualTo(1);

        // Verify migration records
        Integer migrationCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE success = true",
                Integer.class
        );

        assertThat(migrationCount).isGreaterThanOrEqualTo(1);
    }
}
