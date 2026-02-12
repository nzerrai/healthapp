package com.healthapp.adapter.outbound.datasource.canadian.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for CnfNutrientMapper.
 * Story 1.5: CNF & CoFID Adapters - AC#1
 */
class CnfNutrientMapperTest {

    private CnfNutrientMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new CnfNutrientMapper();
    }

    @Test
    void shouldMapCnfCodeToInfoodsCode() {
        // When: Getting INFOODS code for CNF nutrient code
        String infoodsCode = mapper.getInfoodsCode("200");

        // Then: Should return correct mapping
        assertThat(infoodsCode).isEqualTo("PROT");
    }

    @Test
    void shouldMapCnfEnergyCodesCorrectly() {
        // When: Getting INFOODS codes for CNF energy codes
        String kcalCode = mapper.getInfoodsCode("111");
        String kjCode = mapper.getInfoodsCode("110");

        // Then: Should map to correct INFOODS energy codes
        assertThat(kcalCode).isEqualTo("ENERC_KCAL");
        assertThat(kjCode).isEqualTo("ENERC_KJOUL");
    }

    @Test
    void shouldMapCnfNameToInfoodsCode() {
        // When: Getting INFOODS code for CNF nutrient name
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
        // When: Getting total number of mappings
        int count = mapper.getMappingCount();

        // Then: Should load all CNF mappings from CSV
        assertThat(count).isGreaterThan(30);  // CNF has 37 mappings
    }

    @Test
    void shouldCheckIfCodeIsMappable() {
        // When: Checking if codes are mappable
        boolean proteinMappable = mapper.isMappable("200");
        boolean invalidMappable = mapper.isMappable("999");

        // Then: Valid CNF codes should be mappable
        assertThat(proteinMappable).isTrue();
        assertThat(invalidMappable).isFalse();
    }

    @Test
    void shouldLoadAllMicronutrientMappings() {
        // When: Checking specific micronutrient mappings
        String ironCode = mapper.getInfoodsCode("303");
        String calciumCode = mapper.getInfoodsCode("301");
        String vitaminACode = mapper.getInfoodsCode("320");

        // Then: Should have all micronutrient mappings
        assertThat(ironCode).isEqualTo("FE");
        assertThat(calciumCode).isEqualTo("CA");
        assertThat(vitaminACode).isEqualTo("VITA_RAE");
    }
}
