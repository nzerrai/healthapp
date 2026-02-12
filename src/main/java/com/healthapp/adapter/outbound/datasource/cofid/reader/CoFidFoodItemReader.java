package com.healthapp.adapter.outbound.datasource.cofid.reader;

import com.healthapp.adapter.outbound.datasource.cofid.dto.CoFidFoodResponse;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

/**
 * Spring Batch ItemReader for CoFID CSV files.
 * Reads CoFID food data from CSV and maps to CoFidFoodResponse DTOs.
 * Story 1.5: CNF & CoFID Adapters - AC#1
 */
@Component
public class CoFidFoodItemReader {

    /**
     * Create FlatFileItemReader for CoFID CSV files.
     *
     * @param csvResource Path to CoFID CSV file
     * @return Configured FlatFileItemReader for CoFidFoodResponse
     */
    public FlatFileItemReader<CoFidFoodResponse> createReader(Resource csvResource) {
        FlatFileItemReader<CoFidFoodResponse> reader = new FlatFileItemReader<>();
        reader.setResource(csvResource);
        reader.setLineMapper(createLineMapper());
        reader.setLinesToSkip(1);  // Skip header row
        return reader;
    }

    /**
     * Create LineMapper for parsing CoFID CSV rows.
     * Maps CSV columns to CoFidFoodResponse properties.
     */
    private LineMapper<CoFidFoodResponse> createLineMapper() {
        DefaultLineMapper<CoFidFoodResponse> lineMapper = new DefaultLineMapper<>();

        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setDelimiter(",");
        tokenizer.setNames(
            "foodCode", "foodName", "energyKj", "energyKcal",
            "protein", "fat", "carbohydrate", "fiber", "sugar",
            "calcium", "iron", "magnesium", "phosphorus", "potassium", "sodium", "zinc",
            "vitaminA", "vitaminC", "vitaminD", "vitaminE", "vitaminK", "vitaminB12",
            "folate", "niacin", "riboflavin", "thiamine", "vitaminB6",
            "copper", "manganese", "selenium", "cholesterol", "saturatedFat",
            "monounsaturatedFat", "polyunsaturatedFat", "alcohol"
        );

        lineMapper.setLineTokenizer(tokenizer);
        lineMapper.setFieldSetMapper(fieldSet -> {
            CoFidFoodResponse food = new CoFidFoodResponse();
            food.setFoodCode(fieldSet.readString("foodCode"));
            food.setFoodName(fieldSet.readString("foodName"));

            // Energy values
            Double energyKj = fieldSet.readDouble("energyKj");
            if (energyKj > 0) food.setEnergyKj(energyKj);

            Double energyKcal = fieldSet.readDouble("energyKcal");
            if (energyKcal > 0) food.setEnergyKcal(energyKcal);

            // Macronutrients
            Double protein = fieldSet.readDouble("protein");
            if (protein > 0) food.setProtein(protein);

            Double fat = fieldSet.readDouble("fat");
            if (fat > 0) food.setFat(fat);

            Double carbs = fieldSet.readDouble("carbohydrate");
            if (carbs > 0) food.setCarbohydrate(carbs);

            Double fiber = fieldSet.readDouble("fiber");
            if (fiber > 0) food.setFiber(fiber);

            Double sugar = fieldSet.readDouble("sugar");
            if (sugar > 0) food.setSugar(sugar);

            // Minerals
            Double calcium = fieldSet.readDouble("calcium");
            if (calcium > 0) food.setCalcium(calcium);

            Double iron = fieldSet.readDouble("iron");
            if (iron > 0) food.setIron(iron);

            Double magnesium = fieldSet.readDouble("magnesium");
            if (magnesium > 0) food.setMagnesium(magnesium);

            Double phosphorus = fieldSet.readDouble("phosphorus");
            if (phosphorus > 0) food.setPhosphorus(phosphorus);

            Double potassium = fieldSet.readDouble("potassium");
            if (potassium > 0) food.setPotassium(potassium);

            Double sodium = fieldSet.readDouble("sodium");
            if (sodium > 0) food.setSodium(sodium);

            Double zinc = fieldSet.readDouble("zinc");
            if (zinc > 0) food.setZinc(zinc);

            // Vitamins
            Double vitaminA = fieldSet.readDouble("vitaminA");
            if (vitaminA > 0) food.setVitaminA(vitaminA);

            Double vitaminC = fieldSet.readDouble("vitaminC");
            if (vitaminC > 0) food.setVitaminC(vitaminC);

            Double vitaminD = fieldSet.readDouble("vitaminD");
            if (vitaminD > 0) food.setVitaminD(vitaminD);

            Double vitaminE = fieldSet.readDouble("vitaminE");
            if (vitaminE > 0) food.setVitaminE(vitaminE);

            Double vitaminK = fieldSet.readDouble("vitaminK");
            if (vitaminK > 0) food.setVitaminK(vitaminK);

            Double vitaminB12 = fieldSet.readDouble("vitaminB12");
            if (vitaminB12 > 0) food.setVitaminB12(vitaminB12);

            Double folate = fieldSet.readDouble("folate");
            if (folate > 0) food.setFolate(folate);

            Double niacin = fieldSet.readDouble("niacin");
            if (niacin > 0) food.setNiacin(niacin);

            Double riboflavin = fieldSet.readDouble("riboflavin");
            if (riboflavin > 0) food.setRiboflavin(riboflavin);

            Double thiamine = fieldSet.readDouble("thiamine");
            if (thiamine > 0) food.setThiamine(thiamine);

            Double vitaminB6 = fieldSet.readDouble("vitaminB6");
            if (vitaminB6 > 0) food.setVitaminB6(vitaminB6);

            Double copper = fieldSet.readDouble("copper");
            if (copper > 0) food.setCopper(copper);

            Double manganese = fieldSet.readDouble("manganese");
            if (manganese > 0) food.setManganese(manganese);

            Double selenium = fieldSet.readDouble("selenium");
            if (selenium > 0) food.setSelenium(selenium);

            // Other nutrients
            Double cholesterol = fieldSet.readDouble("cholesterol");
            if (cholesterol > 0) food.setCholesterol(cholesterol);

            Double saturatedFat = fieldSet.readDouble("saturatedFat");
            if (saturatedFat > 0) food.setSaturatedFat(saturatedFat);

            Double monounsaturatedFat = fieldSet.readDouble("monounsaturatedFat");
            if (monounsaturatedFat > 0) food.setMonounsaturatedFat(monounsaturatedFat);

            Double polyunsaturatedFat = fieldSet.readDouble("polyunsaturatedFat");
            if (polyunsaturatedFat > 0) food.setPolyunsaturatedFat(polyunsaturatedFat);

            Double alcohol = fieldSet.readDouble("alcohol");
            if (alcohol > 0) food.setAlcohol(alcohol);

            return food;
        });

        return lineMapper;
    }
}
