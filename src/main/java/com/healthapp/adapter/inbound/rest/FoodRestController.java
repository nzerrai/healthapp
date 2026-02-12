package com.healthapp.adapter.inbound.rest;

import com.healthapp.adapter.inbound.rest.dto.FoodDto;
import com.healthapp.adapter.inbound.rest.dto.FoodPageDto;
import com.healthapp.adapter.inbound.rest.dto.StatisticsDto;
import com.healthapp.adapter.outbound.persistence.ExtractionStatisticsAdapter;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.FoodRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller for Food extraction API
 * Story 2.4: Extraction Data API
 */
@RestController
@RequestMapping("/api/v1/foods")
@Tag(name = "Food Extraction", description = "API for accessing extracted food data")
@Transactional(readOnly = true)
public class FoodRestController {

    private final FoodRepository foodRepository;
    private final ExtractionStatisticsAdapter statisticsAdapter;

    public FoodRestController(FoodRepository foodRepository, ExtractionStatisticsAdapter statisticsAdapter) {
        this.foodRepository = foodRepository;
        this.statisticsAdapter = statisticsAdapter;
    }

    /**
     * GET /api/v1/foods - Return paginated list of foods
     */
    @GetMapping
    @Operation(summary = "Get paginated list of foods",
            description = "Returns a paginated list of foods with optional source filtering")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved foods",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = FoodPageDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid parameters"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<FoodPageDto> getFoods(
            @Parameter(description = "Data source (CNF, COFID, CIQUAL, USDA, PFAF, DUKE)")
            @RequestParam(required = false) String source,
            @Parameter(description = "Page offset (default: 0)")
            @RequestParam(defaultValue = "0") int offset,
            @Parameter(description = "Page size limit (default: 20, max: 100)")
            @RequestParam(defaultValue = "20") int limit) {

        // Validate parameters
        if (limit <= 0 || limit > 100) {
            limit = 20;
        }
        if (offset < 0) {
            offset = 0;
        }

        List<Food> foods;
        long total;

        // Fetch foods (with or without source filter)
        if (source != null && !source.trim().isEmpty()) {
            // Calculate page number from offset
            int pageNumber = offset / limit;
            foods = foodRepository.findBySource(source, pageNumber, limit);
            total = foodRepository.findBySource(source).size();
        } else {
            // Get all foods and apply pagination
            List<Food> allFoods = foodRepository.findAll();
            total = allFoods.size();

            // Manual pagination for all foods
            int fromIndex = Math.min(offset, (int) total);
            int toIndex = Math.min(offset + limit, (int) total);
            if (fromIndex < toIndex) {
                foods = allFoods.subList(fromIndex, toIndex);
            } else {
                foods = new ArrayList<>();
            }
        }

        // Convert to DTOs
        List<FoodDto> foodDtos = foods.stream()
                .map(this::foodToDto)
                .collect(Collectors.toList());

        // Create pagination metadata
        boolean hasMore = (offset + limit) < total;
        FoodPageDto.PaginationMetadata pagination = new FoodPageDto.PaginationMetadata(
                total, limit, offset, hasMore);

        FoodPageDto response = new FoodPageDto(foodDtos, pagination);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/foods/stats - Return extraction statistics
     */
    @GetMapping("/stats")
    @Operation(summary = "Get extraction statistics",
            description = "Returns statistics about extracted foods including counts by source, quality metrics, and deduplication info")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved statistics",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = StatisticsDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<StatisticsDto> getStatistics() {
        StatisticsDto stats = statisticsAdapter.getStatistics();
        return ResponseEntity.ok(stats);
    }

    /**
     * Convert Food domain model to FoodDto
     */
    private FoodDto foodToDto(Food food) {
        Double energyKcal = null;

        // Try to extract energy from nutrients
        if (food.getNutrients() != null && !food.getNutrients().isEmpty()) {
            // For now, this is simplified - in real scenario would extract ENERGY nutrient
            energyKcal = 0.0;
        }

        return new FoodDto(
                food.getId(),
                food.getName(),
                food.getSource(),
                energyKcal,
                food.getExtractionDate()
        );
    }
}
