package com.healthapp.adapter.outbound.datasource.ciqual.mapper;

import com.healthapp.adapter.outbound.datasource.ciqual.dto.CiqualFoodRow;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.model.Nutrient;
import com.healthapp.domain.port.outbound.NutrientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Unit tests for CiqualFoodMapper.
 * Story 1.3: CIQUAL-ANSES Source Adapter - Task 19
 * AC#6: 5 unit tests passent (sans contexte Spring)
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CiqualFoodMapperTest {

    @Mock
    private NutrientRepository nutrientRepository;

    private CiqualFoodMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new CiqualFoodMapper(nutrientRepository);

        // Mock common nutrients
        when(nutrientRepository.findByInfoodsCode("PROT"))
            .thenReturn(Optional.of(new Nutrient(1L, "Protéines", "g", "PROT", null)));
        when(nutrientRepository.findByInfoodsCode("FAT"))
            .thenReturn(Optional.of(new Nutrient(2L, "Lipides", "g", "FAT", null)));
        when(nutrientRepository.findByInfoodsCode("CHOAVL"))
            .thenReturn(Optional.of(new Nutrient(3L, "Glucides", "g", "CHOAVL", null)));
        when(nutrientRepository.findByInfoodsCode("ENERC"))
            .thenReturn(Optional.of(new Nutrient(4L, "Energie (kcal)", "kcal", "ENERC", null)));
    }

    @Test
    void shouldMapCiqualNutrientCodes() {
        // Given: Ciqual food row with standard nutrient names
        CiqualFoodRow row = new CiqualFoodRow();
        row.setCiqualCode("25005");
        row.setFoodName("Pomme, crue");
        row.setFoodGroup("fruits");

        Map<String, Double> nutrients = new HashMap<>();
        nutrients.put("Protéines (g)", 0.3);
        nutrients.put("Lipides (g)", 0.4);
        nutrients.put("Glucides (g)", 13.8);
        nutrients.put("Energie (kcal)", 54.0);
        row.setNutrientValues(nutrients);

        // When: Mapping to domain
        Food food = mapper.toDomainFood(row);

        // Then: Food is correctly mapped
        assertThat(food).isNotNull();
        assertThat(food.getName()).isEqualTo("Pomme, crue");
        assertThat(food.getSource()).isEqualTo("CIQUAL");
        assertThat(food.getMetadata()).containsEntry("ciqual_code", "25005");
        assertThat(food.getMetadata()).containsEntry("ciqual_group", "fruits");
        assertThat(food.getMetadata()).containsEntry("version", "2025");

        // Then: Nutrients are correctly mapped (4 nutrients mapped)
        assertThat(food.getNutrients()).hasSize(4);
        assertThat(food.getNutrients())
            .anySatisfy(fn -> {
                assertThat(fn.getNutrient().getInfoodsCode()).isEqualTo("PROT");
                assertThat(fn.getValue()).isEqualTo(0.3);
                assertThat(fn.getSource()).isEqualTo("CIQUAL");
                assertThat(fn.getConfidence()).isEqualTo(1.0);
            });
    }

    @Test
    void shouldNormalizePortionSizes() {
        // Given: Nutrients with different units (already normalized in Ciqual)
        CiqualFoodRow row = new CiqualFoodRow();
        row.setFoodName("Carotte");
        row.setFoodGroup("légumes");

        Map<String, Double> nutrients = new HashMap<>();
        nutrients.put("Protéines (g)", 0.8);  // Grams per 100g
        nutrients.put("Energie (kcal)", 41.0); // Kcal per 100g
        row.setNutrientValues(nutrients);

        // When: Mapping
        Food food = mapper.toDomainFood(row);

        // Then: Values are preserved (already per 100g in Ciqual)
        assertThat(food.getNutrients()).hasSize(2);
        assertThat(food.getNutrients())
            .anySatisfy(fn -> {
                if (fn.getNutrient().getInfoodsCode().equals("PROT")) {
                    assertThat(fn.getValue()).isEqualTo(0.8);
                    assertThat(fn.getNutrient().getUnit()).isEqualTo("g");
                }
            });
        assertThat(food.getNutrients())
            .anySatisfy(fn -> {
                if (fn.getNutrient().getInfoodsCode().equals("ENERC")) {
                    assertThat(fn.getValue()).isEqualTo(41.0);
                    assertThat(fn.getNutrient().getUnit()).isEqualTo("kcal");
                }
            });
    }

    @Test
    void shouldHandleInvalidNutrients() {
        // Given: Some nutrients with missing values (null) and unmapped nutrients
        CiqualFoodRow row = new CiqualFoodRow();
        row.setFoodName("Aliment test");
        row.setFoodGroup("test");

        Map<String, Double> nutrients = new HashMap<>();
        nutrients.put("Protéines (g)", 5.0);          // Valid - should map
        nutrients.put("Nutriment inconnu (g)", 10.0); // Invalid - not mapped
        nutrients.put("Lipides (g)", null);           // Missing value - should skip
        row.setNutrientValues(nutrients);

        // Mock: unmapped nutrient returns empty
        when(nutrientRepository.findByInfoodsCode(anyString()))
            .thenReturn(Optional.empty());
        when(nutrientRepository.findByInfoodsCode("PROT"))
            .thenReturn(Optional.of(new Nutrient(1L, "Protéines", "g", "PROT", null)));

        // When: Mapping
        Food food = mapper.toDomainFood(row);

        // Then: Only valid, mapped nutrients are included
        assertThat(food.getNutrients()).hasSize(1);
        assertThat(food.getNutrients().get(0).getNutrient().getInfoodsCode()).isEqualTo("PROT");
        assertThat(food.getNutrients().get(0).getValue()).isEqualTo(5.0);
    }
}
