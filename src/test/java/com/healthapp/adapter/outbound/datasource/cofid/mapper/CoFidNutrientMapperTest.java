package com.healthapp.adapter.outbound.datasource.cofid.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for CoFidNutrientMapper.
 * Story 1.5: CNF & CoFID Adapters - AC#1
 */
class CoFidNutrientMapperTest {

    private CoFidNutrientMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new CoFidNutrientMapper();
    }

    @Test
    void shouldMapCofidCodeToInfoodsCode() {
        // When: Getting INFOODS code for CoFID code
        String infoodsCode = mapper.getInfoodsCode("PROT");

        // Then: Should return correct mapping
        assertThat(infoodsCode).isEqualTo("PROT");
    }

    @Test
    void shouldMapCofidEnergyCodeToInfoodsCode() {
        // When: Getting INFOODS code for CoFID energy code
        String kcalCode = mapper.getInfoodsCode("ENEC");
        String kjCode = mapper.getInfoodsCode("ENEK");

        // Then: Should map to INFOODS energy codes
        assertThat(kcalCode).isEqualTo("ENERC_KCAL");
        assertThat(kjCode).isEqualTo("ENERC_KJOUL");
    }

    @Test
    void shouldMapCofidNameToInfoodsCode() {
        // When: Getting INFOODS code for CoFID nutrient name
        String infoodsCode = mapper.getInfoodsCodeByName("Protein");

        // Then: Should return correct mapping (case-insensitive)
        assertThat(infoodsCode).isEqualTo("PROT");
    }

    @Test
    void shouldHandleCaseInsensitiveNameMapping() {
        // When: Getting INFOODS code with different cases
        String upper = mapper.getInfoodsCodeByName("CALCIUM");
        String lower = mapper.getInfoodsCodeByName("calcium");
        String mixed = mapper.getInfoodsCodeByName("CalCium");

        // Then: Should handle all cases
        assertThat(upper).isEqualTo("CA");
        assertThat(lower).isEqualTo("CA");
        assertThat(mixed).isEqualTo("CA");
    }

    @Test
    void shouldReturnMappingCount() {
        // When: Getting mapping count
        int count = mapper.getMappingCount();

        // Then: Should load all mappings from CSV
        assertThat(count).isGreaterThan(20);  // CoFID has 34 mappings
    }

    @Test
    void shouldCheckIfCodeIsMappable() {
        // When: Checking if codes are mappable
        boolean proteinMappable = mapper.isMappable("PROT");
        boolean invalidMappable = mapper.isMappable("INVALID_CODE");

        // Then: Valid codes should be mappable, invalid codes shouldn't
        assertThat(proteinMappable).isTrue();
        assertThat(invalidMappable).isFalse();
    }
}
