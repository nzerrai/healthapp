package com.healthapp.domain.service;

import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.FoodRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pure domain unit tests for FoodManagementService
 * NO Spring dependencies - tests business logic in isolation
 */
class FoodManagementServiceTest {

    private FoodRepository mockRepository;
    private FoodManagementService service;

    @BeforeEach
    void setUp() {
        mockRepository = Mockito.mock(FoodRepository.class);
        service = new FoodManagementService(mockRepository);
    }

    @Test
    @DisplayName("Should create food successfully with valid data")
    void shouldCreateFoodSuccessfully() {
        // Given
        Food food = new Food("Apple", "USDA", LocalDateTime.now(), Map.of("key", "value"));
        Food savedFood = new Food(1L, "Apple", "USDA", LocalDateTime.now(), Map.of("key", "value"));
        when(mockRepository.save(any(Food.class))).thenReturn(savedFood);

        // When
        Food result = service.createFood(food);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(mockRepository, times(1)).save(food);
    }

    @Test
    @DisplayName("Should throw exception when creating food with null object")
    void shouldThrowExceptionWhenCreatingNullFood() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.createFood(null)
        );
        assertEquals("Food cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when creating food with blank name")
    void shouldThrowExceptionWhenCreatingFoodWithBlankName() {
        // Given
        Food food = new Food("", "USDA", LocalDateTime.now(), null);

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.createFood(food)
        );
        assertEquals("Food name is required", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when creating food with name exceeding 255 characters")
    void shouldThrowExceptionWhenCreatingFoodWithTooLongName() {
        // Given
        String longName = "A".repeat(256);
        Food food = new Food(longName, "USDA", LocalDateTime.now(), null);

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.createFood(food)
        );
        assertEquals("Food name must not exceed 255 characters", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when creating food with invalid source")
    void shouldThrowExceptionWhenCreatingFoodWithInvalidSource() {
        // Given
        Food food = new Food("Apple", "INVALID_SOURCE", LocalDateTime.now(), null);

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.createFood(food)
        );
        assertTrue(exception.getMessage().contains("Invalid source"));
    }

    @Test
    @DisplayName("Should throw exception when creating food without extraction date")
    void shouldThrowExceptionWhenCreatingFoodWithoutExtractionDate() {
        // Given
        Food food = new Food("Apple", "USDA", null, null);

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.createFood(food)
        );
        assertEquals("Extraction date is required", exception.getMessage());
    }

    @Test
    @DisplayName("Should update food successfully")
    void shouldUpdateFoodSuccessfully() {
        // Given
        Food food = new Food(1L, "Apple Updated", "USDA", LocalDateTime.now(), null);
        when(mockRepository.save(any(Food.class))).thenReturn(food);

        // When
        Food result = service.updateFood(food);

        // Then
        assertNotNull(result);
        assertEquals("Apple Updated", result.getName());
        verify(mockRepository, times(1)).save(food);
    }

    @Test
    @DisplayName("Should throw exception when updating food without ID")
    void shouldThrowExceptionWhenUpdatingFoodWithoutId() {
        // Given
        Food food = new Food("Apple", "USDA", LocalDateTime.now(), null);

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.updateFood(food)
        );
        assertEquals("Food ID is required for update", exception.getMessage());
    }

    @Test
    @DisplayName("Should delete food successfully")
    void shouldDeleteFoodSuccessfully() {
        // Given
        Long foodId = 1L;
        doNothing().when(mockRepository).deleteById(foodId);

        // When
        service.deleteFood(foodId);

        // Then
        verify(mockRepository, times(1)).deleteById(foodId);
    }

    @Test
    @DisplayName("Should throw exception when deleting food with null ID")
    void shouldThrowExceptionWhenDeletingFoodWithNullId() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.deleteFood(null)
        );
        assertEquals("Food ID is required for deletion", exception.getMessage());
    }

    @Test
    @DisplayName("Should get food by ID successfully")
    void shouldGetFoodByIdSuccessfully() {
        // Given
        Long foodId = 1L;
        Food food = new Food(foodId, "Apple", "USDA", LocalDateTime.now(), null);
        when(mockRepository.findById(foodId)).thenReturn(Optional.of(food));

        // When
        Optional<Food> result = service.getFoodById(foodId);

        // Then
        assertTrue(result.isPresent());
        assertEquals("Apple", result.get().getName());
        verify(mockRepository, times(1)).findById(foodId);
    }

    @Test
    @DisplayName("Should throw exception when getting food with null ID")
    void shouldThrowExceptionWhenGettingFoodWithNullId() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.getFoodById(null)
        );
        assertEquals("Food ID cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should get all foods successfully")
    void shouldGetAllFoodsSuccessfully() {
        // Given
        List<Food> foods = Arrays.asList(
            new Food(1L, "Apple", "USDA", LocalDateTime.now(), null),
            new Food(2L, "Banana", "CIQUAL", LocalDateTime.now(), null)
        );
        when(mockRepository.findAll()).thenReturn(foods);

        // When
        List<Food> result = service.getAllFoods();

        // Then
        assertEquals(2, result.size());
        verify(mockRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should get foods by source with pagination successfully")
    void shouldGetFoodsBySourceWithPaginationSuccessfully() {
        // Given
        String source = "USDA";
        List<Food> foods = Collections.singletonList(
            new Food(1L, "Apple", "USDA", LocalDateTime.now(), null)
        );
        when(mockRepository.findBySource(source, 0, 10)).thenReturn(foods);

        // When
        List<Food> result = service.getFoodsBySource(source, 0, 10);

        // Then
        assertEquals(1, result.size());
        assertEquals("Apple", result.get(0).getName());
        verify(mockRepository, times(1)).findBySource(source, 0, 10);
    }

    @Test
    @DisplayName("Should throw exception when getting foods by source with null source")
    void shouldThrowExceptionWhenGettingFoodsByNullSource() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.getFoodsBySource(null, 0, 10)
        );
        assertEquals("Source is required", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when getting foods by source with negative page")
    void shouldThrowExceptionWhenGettingFoodsBySourceWithNegativePage() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.getFoodsBySource("USDA", -1, 10)
        );
        assertEquals("Page number cannot be negative", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when getting foods by source with zero or negative size")
    void shouldThrowExceptionWhenGettingFoodsBySourceWithZeroSize() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.getFoodsBySource("USDA", 0, 0)
        );
        assertEquals("Page size must be positive", exception.getMessage());
    }
}
