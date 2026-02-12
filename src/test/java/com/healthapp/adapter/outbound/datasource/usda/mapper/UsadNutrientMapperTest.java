package com.healthapp.adapter.outbound.datasource.usda.mapper;

import com.healthapp.adapter.outbound.datasource.usda.dto.UsadFoodNutrientResponse;
import com.healthapp.adapter.outbound.datasource.usda.dto.UsadNutrientResponse;
import com.healthapp.domain.model.FoodNutrient;
import com.healthapp.domain.model.Nutrient;
import com.healthapp.domain.port.outbound.NutrientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Unit tests for UsadNutrientMapper.
 * Story 1.4: USDA FoodData Central Source Adapter - AC#1
 * Tests USDA nutrient ID → INFOODS code mapping and unit conversions.
 */
@ExtendWith(MockitoExtension.class)
class UsadNutrientMapperTest {

    @Mock
    private NutrientRepository nutrientRepository;

    private UsadNutrientMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new UsadNutrientMapper(nutrientRepository);
    }

    @Test
    void shouldMapFdcIdToInfoodsCode() {
        // Given: USDA nutrient ID 203 (Protein) should map to INFOODS "PROT"
        String infoodsCode = mapper.getInfoodsCode(203);

        // Then: Should return correct INFOODS code
        assertThat(infoodsCode).isEqualTo("PROT");
    }

    @Test
    void shouldParseNutrientUnits() throws Exception {
        // Given: USDA nutrient response with value in grams
        UsadNutrientResponse usdaNutrient = new UsadNutrientResponse();
        usdaNutrient.setId(203); // Protein
        usdaNutrient.setName("Protein");
        usdaNutrient.setUnitName("g");

        UsadFoodNutrientResponse foodNutrient = new UsadFoodNutrientResponse();
        foodNutrient.setNutrient(usdaNutrient);
        foodNutrient.setAmount(12.5);

        // Mock repository
        Nutrient mockNutrient = new Nutrient(1L, "Protein", "g", "PROT", null);
        when(nutrientRepository.findByInfoodsCode("PROT")).thenReturn(Optional.of(mockNutrient));

        // When: Mapping to domain
        FoodNutrient result = mapper.toDomainFoodNutrient(foodNutrient, "USDA");

        // Then: Should preserve unit and value
        assertThat(result).isNotNull();
        assertThat(result.getNutrient().getUnit()).isEqualTo("g");
        assertThat(result.getValue()).isEqualTo(12.5);
        assertThat(result.getSource()).isEqualTo("USDA");
        assertThat(result.getConfidence()).isEqualTo(1.0);
    }

    @Test
    void shouldConvertVitaminAFromIUToMicrograms() throws Exception {
        // Given: USDA Vitamin A in IU (nutrient ID 318)
        UsadNutrientResponse usdaNutrient = new UsadNutrientResponse();
        usdaNutrient.setId(318); // Vitamin A IU
        usdaNutrient.setName("Vitamin A IU");
        usdaNutrient.setUnitName("IU");

        UsadFoodNutrientResponse foodNutrient = new UsadFoodNutrientResponse();
        foodNutrient.setNutrient(usdaNutrient);
        foodNutrient.setAmount(1000.0); // 1000 IU

        // Mock repository
        Nutrient mockNutrient = new Nutrient(1L, "Vitamin A", "IU", "VITA", null);
        when(nutrientRepository.findByInfoodsCode("VITA")).thenReturn(Optional.of(mockNutrient));

        // When: Mapping to domain (should apply conversion factor 0.3)
        FoodNutrient result = mapper.toDomainFoodNutrient(foodNutrient, "USDA");

        // Then: Should convert IU to µg: 1000 IU * 0.3 = 300 µg
        assertThat(result).isNotNull();
        assertThat(result.getValue()).isEqualTo(300.0);
    }

    @Test
    void shouldSkipUnmappedNutrients() {
        // Given: USDA nutrient ID that has no INFOODS mapping
        UsadNutrientResponse usdaNutrient = new UsadNutrientResponse();
        usdaNutrient.setId(99999); // Non-existent nutrient ID
        usdaNutrient.setName("Unknown Nutrient");

        UsadFoodNutrientResponse foodNutrient = new UsadFoodNutrientResponse();
        foodNutrient.setNutrient(usdaNutrient);
        foodNutrient.setAmount(5.0);

        // When: Mapping to domain
        FoodNutrient result = mapper.toDomainFoodNutrient(foodNutrient, "USDA");

        // Then: Should return null (skip unmapped nutrient)
        assertThat(result).isNull();
    }

    @Test
    void shouldHandleNullAmount() {
        // Given: USDA nutrient with null amount
        UsadNutrientResponse usdaNutrient = new UsadNutrientResponse();
        usdaNutrient.setId(203); // Protein
        usdaNutrient.setName("Protein");

        UsadFoodNutrientResponse foodNutrient = new UsadFoodNutrientResponse();
        foodNutrient.setNutrient(usdaNutrient);
        foodNutrient.setAmount(null); // No value

        // When: Mapping to domain
        FoodNutrient result = mapper.toDomainFoodNutrient(foodNutrient, "USDA");

        // Then: Should return null (no data available)
        assertThat(result).isNull();
    }

    @Test
    void shouldLoadMappingsFromCsv() {
        // When: Mapper is initialized (CSV loaded in constructor)
        int mappingCount = mapper.getMappingCount();

        // Then: Should have loaded nutrient mappings (60+ mappings in CSV)
        assertThat(mappingCount).isGreaterThan(50);
        assertThat(mapper.isMappable(203)).isTrue(); // Protein
        assertThat(mapper.isMappable(204)).isTrue(); // Fat
        assertThat(mapper.isMappable(205)).isTrue(); // Carbohydrate
    }

    @Test
    void shouldCreateNutrientIfNotExists() throws Exception {
        // Given: USDA nutrient that doesn't exist in repository
        UsadNutrientResponse usdaNutrient = new UsadNutrientResponse();
        usdaNutrient.setId(203); // Protein
        usdaNutrient.setName("Protein");
        usdaNutrient.setUnitName("g");

        UsadFoodNutrientResponse foodNutrient = new UsadFoodNutrientResponse();
        foodNutrient.setNutrient(usdaNutrient);
        foodNutrient.setAmount(10.0);

        // Mock repository: not found, then saved
        when(nutrientRepository.findByInfoodsCode("PROT")).thenReturn(Optional.empty());
        Nutrient savedNutrient = new Nutrient(1L, "Protein", "g", "PROT", null);
        when(nutrientRepository.save(any(Nutrient.class))).thenReturn(savedNutrient);

        // When: Mapping to domain
        FoodNutrient result = mapper.toDomainFoodNutrient(foodNutrient, "USDA");

        // Then: Should create and save new nutrient
        assertThat(result).isNotNull();
        assertThat(result.getNutrient().getInfoodsCode()).isEqualTo("PROT");
    }
}
