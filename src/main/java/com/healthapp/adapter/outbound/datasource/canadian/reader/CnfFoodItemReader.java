package com.healthapp.adapter.outbound.datasource.canadian.reader;

import com.healthapp.adapter.outbound.datasource.canadian.dto.CnfFoodResponse;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.batch.item.file.transform.FieldSet;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

/**
 * Spring Batch ItemReader for CNF CSV files.
 * Reads CNF food data from CSV and maps to CnfFoodResponse DTOs.
 * Story 1.5: CNF & CoFID Adapters - AC#1
 */
@Component
public class CnfFoodItemReader {

    /**
     * Create FlatFileItemReader for CNF CSV files.
     *
     * @param csvResource Path to CNF CSV file
     * @return Configured FlatFileItemReader for CnfFoodResponse
     */
    public FlatFileItemReader<CnfFoodResponse> createReader(Resource csvResource) {
        FlatFileItemReader<CnfFoodResponse> reader = new FlatFileItemReader<>();
        reader.setResource(csvResource);
        reader.setLineMapper(createLineMapper());
        reader.setLinesToSkip(1);  // Skip header row
        return reader;
    }

    /**
     * Create LineMapper for parsing CNF CSV rows.
     * Maps CSV columns to CnfFoodResponse properties with null-safe handling.
     * Validates required fields and gracefully handles missing optional fields.
     */
    private LineMapper<CnfFoodResponse> createLineMapper() {
        DefaultLineMapper<CnfFoodResponse> lineMapper = new DefaultLineMapper<>();

        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setDelimiter(",");
        tokenizer.setNames(
            "foodCode", "foodName", "energyKcal", "energyKj",
            "protein", "fat", "carbohydrate", "fiber",
            "vitaminA", "vitaminC", "vitaminD", "iron", "calcium"
        );

        lineMapper.setLineTokenizer(tokenizer);
        lineMapper.setFieldSetMapper(fieldSet -> {
            CnfFoodResponse food = new CnfFoodResponse();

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

            // Optional numeric fields - handle parse errors gracefully
            try {
                Double energyKcal = fieldSet.readDouble("energyKcal");
                if (energyKcal > 0) food.setEnergyKcal(energyKcal);
            } catch (NumberFormatException e) {
                // Skip invalid energy kcal values
            }

            try {
                Double energyKj = fieldSet.readDouble("energyKj");
                if (energyKj > 0) food.setEnergyKj(energyKj);
            } catch (NumberFormatException e) {
                // Skip invalid energy kJ values
            }

            // Parse all remaining optional numeric fields with error handling
            safeSetDouble(fieldSet, "protein", food::setProtein);
            safeSetDouble(fieldSet, "fat", food::setFat);
            safeSetDouble(fieldSet, "carbohydrate", food::setCarbohydrate);
            safeSetDouble(fieldSet, "fiber", food::setFiber);
            safeSetDouble(fieldSet, "vitaminA", food::setVitaminA);
            safeSetDouble(fieldSet, "vitaminC", food::setVitaminC);
            safeSetDouble(fieldSet, "vitaminD", food::setVitaminD);
            safeSetDouble(fieldSet, "iron", food::setIron);
            safeSetDouble(fieldSet, "calcium", food::setCalcium);

            return food;
        });

        return lineMapper;
    }

    /**
     * Safely parse and set a double field, ignoring parse errors.
     * @param fieldSet Field set from CSV parsing
     * @param fieldName Name of the field to parse
     * @param setter Consumer to set the value if valid
     */
    private void safeSetDouble(FieldSet fieldSet, String fieldName, Consumer<Double> setter) {
        try {
            Double value = fieldSet.readDouble(fieldName);
            if (value > 0) {
                setter.accept(value);
            }
        } catch (NumberFormatException e) {
            // Silently skip invalid numeric values
        }
    }
}
