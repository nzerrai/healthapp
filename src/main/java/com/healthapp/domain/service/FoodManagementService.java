package com.healthapp.domain.service;

import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.inbound.FoodManagementUseCase;
import com.healthapp.domain.port.outbound.FoodRepository;

import java.util.List;
import java.util.Optional;

/**
 * Domain service implementing FoodManagementUseCase
 * NO Spring annotations - this is pure domain logic
 * Business rules and validations are implemented here
 */
public class FoodManagementService implements FoodManagementUseCase {

    private final FoodRepository foodRepository;

    // Pure constructor injection (no @Autowired)
    public FoodManagementService(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    @Override
    public Food createFood(Food food) {
        validateFood(food);
        return foodRepository.save(food);
    }

    @Override
    public Food updateFood(Food food) {
        validateFood(food);
        if (food.getId() == null) {
            throw new IllegalArgumentException("Food ID is required for update");
        }
        return foodRepository.save(food);
    }

    @Override
    public void deleteFood(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Food ID is required for deletion");
        }
        foodRepository.deleteById(id);
    }

    @Override
    public Optional<Food> getFoodById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Food ID cannot be null");
        }
        return foodRepository.findById(id);
    }

    @Override
    public List<Food> getAllFoods() {
        return foodRepository.findAll();
    }

    @Override
    public List<Food> getFoodsBySource(String source, int page, int size) {
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("Source is required");
        }
        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("Page size must be positive");
        }
        return foodRepository.findBySource(source, page, size);
    }

    /**
     * Domain validation logic for Food entity
     */
    private void validateFood(Food food) {
        if (food == null) {
            throw new IllegalArgumentException("Food cannot be null");
        }
        if (food.getName() == null || food.getName().isBlank()) {
            throw new IllegalArgumentException("Food name is required");
        }
        if (food.getName().length() > 255) {
            throw new IllegalArgumentException("Food name must not exceed 255 characters");
        }
        if (food.getSource() == null || food.getSource().isBlank()) {
            throw new IllegalArgumentException("Food source is required");
        }
        if (!isValidSource(food.getSource())) {
            throw new IllegalArgumentException(
                "Invalid source. Must be one of: USDA, CIQUAL, CNF, COFID, PFAF, DUKE"
            );
        }
        if (food.getExtractionDate() == null) {
            throw new IllegalArgumentException("Extraction date is required");
        }
    }

    /**
     * Domain rule: valid data sources
     */
    private boolean isValidSource(String source) {
        return List.of("USDA", "CIQUAL", "CNF", "COFID", "PFAF", "DUKE").contains(source);
    }
}
