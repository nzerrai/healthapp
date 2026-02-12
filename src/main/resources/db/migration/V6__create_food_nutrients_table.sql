-- Story 1.3: CIQUAL-ANSES Source Adapter
-- Create food_nutrients junction table to store nutrient values per food
-- AC#3: Persistence dans `foods` et `food_nutrients`

CREATE TABLE food_nutrients (
    id BIGSERIAL PRIMARY KEY,
    food_id BIGINT NOT NULL REFERENCES foods(id) ON DELETE CASCADE,
    nutrient_id BIGINT NOT NULL REFERENCES nutrients(id),
    value DOUBLE PRECISION NOT NULL,      -- Nutritional value (e.g., 3.5 for 3.5g of protein per 100g)
    source VARCHAR(50) NOT NULL,          -- Data source (e.g., 'CIQUAL', 'USDA')
    confidence DOUBLE PRECISION DEFAULT 1.0, -- Confidence level 0.0-1.0 (1.0 = official data)
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_food_nutrient_source UNIQUE(food_id, nutrient_id, source) -- No duplicates per source
);

-- Index on food_id for quick lookup of all nutrients for a food
CREATE INDEX idx_food_nutrients_food ON food_nutrients(food_id);

-- Index on nutrient_id for quick lookup of all foods with a specific nutrient
CREATE INDEX idx_food_nutrients_nutrient ON food_nutrients(nutrient_id);

-- Composite index for optimized queries (food + nutrient + source)
CREATE INDEX idx_food_nutrients_composite ON food_nutrients(food_id, nutrient_id, source);

-- Comments on table and columns
COMMENT ON TABLE food_nutrients IS 'Junction table storing nutrient composition for each food item';
COMMENT ON COLUMN food_nutrients.value IS 'Nutrient value normalized per 100g of food';
COMMENT ON COLUMN food_nutrients.source IS 'Data source that provided this nutrient value';
COMMENT ON COLUMN food_nutrients.confidence IS 'Confidence level 0.0-1.0 (1.0 = official data, <1.0 = estimated)';
COMMENT ON CONSTRAINT uk_food_nutrient_source ON food_nutrients IS 'Prevents duplicate nutrient values from same source';
