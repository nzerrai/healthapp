package com.healthapp.adapter.outbound.datasource.usda.mapper;

import com.healthapp.adapter.outbound.datasource.usda.dto.UsadFoodComponentResponse;
import com.healthapp.adapter.outbound.datasource.usda.dto.UsadFoodNutrientResponse;
import com.healthapp.adapter.outbound.datasource.usda.dto.UsadFoodResponse;
import com.healthapp.adapter.outbound.datasource.usda.dto.UsadNutrientResponse;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.model.FoodNutrient;
import com.healthapp.domain.model.Nutrient;
import com.healthapp.domain.port.outbound.PhytochemicalRepository;
import com.healthapp.domain.port.outbound.NutrientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import com.healthapp.domain.model.Phytochemical;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Unit tests for UsadFoodMapper.
 * Story 1.4: USDA FoodData Central Source Adapter - AC#1, AC#3
 * Tests food mapping from USDA DTO to domain model with validation.
 */
@ExtendWith(MockitoExtension.class)
class UsadFoodMapperTest {

    @Mock
    private NutrientRepository nutrientRepository;

    @Mock
    private PhytochemicalRepository phytochemicalRepository;

    private UsadNutrientMapper nutrientMapper;
    private UsadPhytochemicalMapper phytochemicalMapper;
    private UsadFoodMapper foodMapper;

    @BeforeEach
    void setUp() {
        nutrientMapper = new UsadNutrientMapper(nutrientRepository);
        phytochemicalMapper = new UsadPhytochemicalMapper(phytochemicalRepository);
        foodMapper = new UsadFoodMapper(nutrientMapper, phytochemicalMapper);
    }

    @Test
    void shouldMapBasicFoodProperties() {
        // Given: USDA food response without nutrients
        UsadFoodResponse usadFood = new UsadFoodResponse();
        usadFood.setFdcId(123456L);
        usadFood.setDescription("Raw spinach");
        usadFood.setDataType("Foundation");
        usadFood.setPublicationDate("2024-01-15");
        usadFood.setFoodNutrients(List.of());
        usadFood.setFoodComponents(List.of());

        // When: Mapping to domain
        Food result = foodMapper.toDomainFood(usadFood);

        // Then: Basic properties should be mapped
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Raw spinach");
        assertThat(result.getSource()).isEqualTo("USDA");
        assertThat(result.getExtractionDate()).isNotNull();
        assertThat(result.getMetadata()).containsKeys("fdcId", "dataType", "publicationDate");
        assertThat(result.getMetadata().get("fdcId")).isEqualTo(123456L);
    }

    @Test
    void shouldMapNutrients() {
        // Given: USDA food with nutrients
        UsadFoodResponse usadFood = new UsadFoodResponse();
        usadFood.setFdcId(111L);
        usadFood.setDescription("Apple");

        UsadNutrientResponse protein = new UsadNutrientResponse();
        protein.setId(203);
        protein.setName("Protein");
        protein.setUnitName("g");

        UsadFoodNutrientResponse foodProtein = new UsadFoodNutrientResponse();
        foodProtein.setNutrient(protein);
        foodProtein.setAmount(0.26);

        usadFood.setFoodNutrients(List.of(foodProtein));

        // Mock nutrient repository
        Nutrient mockNutrient = new Nutrient(1L, "Protein", "g", "PROT", null);
        when(nutrientRepository.findByInfoodsCode("PROT")).thenReturn(Optional.of(mockNutrient));

        // When: Mapping to domain
        Food result = foodMapper.toDomainFood(usadFood);

        // Then: Nutrients should be mapped
        assertThat(result.getNutrients()).isNotNull().hasSize(1);
        FoodNutrient mappedNutrient = result.getNutrients().get(0);
        assertThat(mappedNutrient.getNutrient().getInfoodsCode()).isEqualTo("PROT");
        assertThat(mappedNutrient.getValue()).isEqualTo(0.26);
    }

    @Test
    void shouldExtractPhytochemicals() {
        // Given: USDA food with components containing phytochemicals
        UsadFoodResponse usadFood = new UsadFoodResponse();
        usadFood.setFdcId(222L);
        usadFood.setDescription("Tomato");

        UsadFoodComponentResponse lycopene = new UsadFoodComponentResponse();
        lycopene.setName("Lycopene");
        lycopene.setGramWeight(0.003);
        lycopene.setIsRefuse(false);

        usadFood.setFoodComponents(List.of(lycopene));

        // Mock phytochemical repository
        when(phytochemicalRepository.findByCode(any())).thenReturn(Optional.empty());
        when(phytochemicalRepository.save(any())).thenAnswer(invocation -> {
            Phytochemical p = invocation.getArgument(0);
            return new Phytochemical(1L, p.getCode(), p.getName(), p.getDescription(), null);
        });

        // When: Mapping to domain
        Food result = foodMapper.toDomainFood(usadFood);

        // Then: Phytochemicals should be extracted
        assertThat(result.getPhytochemicals()).isNotNull().hasSize(1);
        assertThat(result.getPhytochemicals().get(0).getPhytochemical().getName()).isEqualTo("Lycopene");
    }

    @Test
    void shouldMapFoodCategoryMetadata() {
        // Given: USDA food with category
        UsadFoodResponse usadFood = new UsadFoodResponse();
        usadFood.setFdcId(333L);
        usadFood.setDescription("Beef steak");
        usadFood.setScientificName("Bos taurus");
        usadFood.setFoodCategory("Beef products");

        // When: Mapping to domain
        Food result = foodMapper.toDomainFood(usadFood);

        // Then: Metadata should include category and scientific name
        assertThat(result.getMetadata())
            .containsEntry("foodCategory", "Beef products")
            .containsEntry("scientificName", "Bos taurus");
    }

    @Test
    void shouldHandleNullInput() {
        // When: Mapping null food
        Food result = foodMapper.toDomainFood(null);

        // Then: Should return null
        assertThat(result).isNull();
    }

    @Test
    void shouldValidateFoodWithSufficientNutrients() {
        // Given: Food with 5+ nutrients (meets AC#3 requirement)
        Food food = new Food();
        food.setName("Spinach");
        food.setNutrients(List.of(
            new FoodNutrient(), new FoodNutrient(), new FoodNutrient(),
            new FoodNutrient(), new FoodNutrient() // 5 nutrients
        ));

        // When: Validating
        boolean valid = foodMapper.isValid(food);

        // Then: Should be valid
        assertThat(valid).isTrue();
    }

    @Test
    void shouldInvalidateFoodWithInsufficientNutrients() {
        // Given: Food with only 4 nutrients (below AC#3 requirement of 5)
        Food food = new Food();
        food.setName("Beef");
        food.setNutrients(List.of(
            new FoodNutrient(), new FoodNutrient(), new FoodNutrient(),
            new FoodNutrient() // Only 4 nutrients
        ));

        // When: Validating
        boolean valid = foodMapper.isValid(food);

        // Then: Should be invalid
        assertThat(valid).isFalse();
    }

    @Test
    void shouldInvalidateFoodWithMissingName() {
        // Given: Food without name
        Food food = new Food();
        food.setName(null);
        food.setNutrients(List.of(
            new FoodNutrient(), new FoodNutrient(), new FoodNutrient(),
            new FoodNutrient(), new FoodNutrient()
        ));

        // When: Validating
        boolean valid = foodMapper.isValid(food);

        // Then: Should be invalid (name is required)
        assertThat(valid).isFalse();
    }

    @Test
    void shouldInvalidateFoodWithBlankName() {
        // Given: Food with blank name
        Food food = new Food();
        food.setName("   ");
        food.setNutrients(List.of(
            new FoodNutrient(), new FoodNutrient(), new FoodNutrient(),
            new FoodNutrient(), new FoodNutrient()
        ));

        // When: Validating
        boolean valid = foodMapper.isValid(food);

        // Then: Should be invalid
        assertThat(valid).isFalse();
    }

    @Test
    void shouldInvalidateNullFood() {
        // When: Validating null food
        boolean valid = foodMapper.isValid(null);

        // Then: Should be invalid
        assertThat(valid).isFalse();
    }
}
