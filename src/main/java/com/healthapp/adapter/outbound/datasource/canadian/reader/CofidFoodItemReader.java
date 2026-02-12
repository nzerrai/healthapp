package com.healthapp.adapter.outbound.datasource.canadian.reader;

import com.healthapp.adapter.outbound.datasource.canadian.dto.CofidFoodResponse;
import com.healthapp.adapter.outbound.datasource.canadian.mapper.CofidNutrientMapper;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.batch.item.file.transform.FieldSet;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

/**
 * Spring Batch ItemReader for CoFID (UK Food Standards Authority) CSV files.
 * Reads CoFID food data from CSV and maps to CofidFoodResponse DTOs.
 *
 * Story 1.5: CNF & CoFID Adapters - AC#1
 *
 * Handles CoFID-specific requirements:
 * - Wildcard values (N, *, N/A) are parsed but handled safely
 * - UK nutrient codes preserved (mapped later in CofidNutrientMapper)
 * - Data quality indicator ("A", "B", "C") tracked for confidence scoring
 */
@Component
public class CofidFoodItemReader {

    private final CofidNutrientMapper nutrientMapper;

    public CofidFoodItemReader(CofidNutrientMapper nutrientMapper) {
        this.nutrientMapper = nutrientMapper;
    }

    /**
     * Create FlatFileItemReader for CoFID CSV files.
     *
     * @param csvResource Path to CoFID CSV file
     * @return Configured FlatFileItemReader for CofidFoodResponse
     */
    public FlatFileItemReader<CofidFoodResponse> createReader(Resource csvResource) {
        FlatFileItemReader<CofidFoodResponse> reader = new FlatFileItemReader<>();
        reader.setResource(csvResource);
        reader.setLineMapper(createLineMapper());
        reader.setLinesToSkip(1);  // Skip header row
        return reader;
    }

    /**
     * Create LineMapper for parsing CoFID CSV rows.
     * Maps CSV columns to CofidFoodResponse properties with wildcard-aware handling.
     */
    private LineMapper<CofidFoodResponse> createLineMapper() {
        DefaultLineMapper<CofidFoodResponse> lineMapper = new DefaultLineMapper<>();

        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setDelimiter(",");
        tokenizer.setNames(
                "foodCode", "foodName", "energyKcal", "energyKj",
                "protein", "fat", "carbohydrate", "sugars", "fiber",
                "vitaminA", "vitaminC", "vitaminD", "iron", "calcium", "sodium",
                "dataQuality"
        );

        lineMapper.setLineTokenizer(tokenizer);
        lineMapper.setFieldSetMapper(fieldSet -> {
            CofidFoodResponse food = new CofidFoodResponse();

            // Required fields - validate not empty
            String foodCode = fieldSet.readString("foodCode");
            String foodName = fieldSet.readString("foodName");

            if (foodCode == null || foodCode.trim().isEmpty()) {
                throw new IllegalArgumentException("foodCode is required");
            }
            if (foodName == null || foodName.trim().isEmpty()) {
                throw new IllegalArgumentException("foodName is required");
            }

            food.setFoodCode(foodCode.trim());
            food.setFoodName(foodName.trim());

            // Data quality indicator
            String dataQuality = fieldSet.readString("dataQuality");
            if (dataQuality != null && !dataQuality.trim().isEmpty()) {
                food.setDataQuality(dataQuality.trim());
            }

            // Optional numeric fields with wildcard-aware parsing
            // Use nutrientMapper to handle CoFID special values
            try {
                String energyKcalStr = fieldSet.readString("energyKcal");
                Double energyKcal = nutrientMapper.parseNumericValue(energyKcalStr);
                if (energyKcal != null && energyKcal > 0) {
                    food.setEnergyKcal(energyKcal);
                }
            } catch (Exception e) {
                // Skip invalid values
            }

            try {
                String energyKjStr = fieldSet.readString("energyKj");
                Double energyKj = nutrientMapper.parseNumericValue(energyKjStr);
                if (energyKj != null && energyKj > 0) {
                    food.setEnergyKj(energyKj);
                }
            } catch (Exception e) {
                // Skip invalid values
            }

            // Parse remaining nutrients using nutrientMapper for wildcard handling
            safeSetNutrient(fieldSet, "protein", food::setProtein);
            safeSetNutrient(fieldSet, "fat", food::setFat);
            safeSetNutrient(fieldSet, "carbohydrate", food::setCarbohydrate);
            safeSetNutrient(fieldSet, "sugars", food::setSugars);
            safeSetNutrient(fieldSet, "fiber", food::setFiber);
            safeSetNutrient(fieldSet, "vitaminA", food::setVitaminA);
            safeSetNutrient(fieldSet, "vitaminC", food::setVitaminC);
            safeSetNutrient(fieldSet, "vitaminD", food::setVitaminD);
            safeSetNutrient(fieldSet, "iron", food::setIron);
            safeSetNutrient(fieldSet, "calcium", food::setCalcium);
            safeSetNutrient(fieldSet, "sodium", food::setSodium);

            return food;
        });

        return lineMapper;
    }

    /**
     * Safely parse and set a nutrient field using CoFID wildcard-aware parsing.
     *
     * @param fieldSet Field set from CSV parsing
     * @param fieldName Name of the field to parse
     * @param setter Consumer to set the value if valid
     */
    private void safeSetNutrient(FieldSet fieldSet, String fieldName, java.util.function.Consumer<Double> setter) {
        try {
            String value = fieldSet.readString(fieldName);
            Double parsedValue = nutrientMapper.parseNumericValue(value);
            if (parsedValue != null && parsedValue > 0) {
                setter.accept(parsedValue);
            }
        } catch (Exception e) {
            // Silently skip invalid or wildcard values
        }
    }
}
