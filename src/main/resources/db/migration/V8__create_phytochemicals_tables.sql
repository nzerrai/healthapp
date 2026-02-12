-- Story 1.4: USDA FoodData Central Source Adapter
-- AC#3: Persistence dans `phytochemicals` et `food_phytochemicals`
-- Create tables for phytochemical data

-- Table: phytochemicals
-- Stores bioactive plant compounds (e.g., Beta-carotene, Quercetin, Lycopene)
CREATE TABLE phytochemicals (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Indexes for phytochemicals
CREATE INDEX idx_phytochemicals_code ON phytochemicals(code);
CREATE INDEX idx_phytochemicals_name ON phytochemicals(name);

-- Table: food_phytochemicals
-- Junction table linking foods to their phytochemical composition
CREATE TABLE food_phytochemicals (
    id BIGSERIAL PRIMARY KEY,
    food_id BIGINT NOT NULL REFERENCES foods(id) ON DELETE CASCADE,
    phytochemical_id BIGINT NOT NULL REFERENCES phytochemicals(id) ON DELETE CASCADE,
    amount DOUBLE PRECISION,
    unit VARCHAR(20),
    source VARCHAR(50) NOT NULL,
    extraction_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT uk_food_phytochemical_source UNIQUE(food_id, phytochemical_id, source)
);

-- Indexes for food_phytochemicals
CREATE INDEX idx_food_phytochemicals_food ON food_phytochemicals(food_id);
CREATE INDEX idx_food_phytochemicals_phyto ON food_phytochemicals(phytochemical_id);
CREATE INDEX idx_food_phytochemicals_composite ON food_phytochemicals(food_id, phytochemical_id, source);

-- Comments for documentation
COMMENT ON TABLE phytochemicals IS 'Bioactive plant compounds with health benefits';
COMMENT ON TABLE food_phytochemicals IS 'Phytochemical composition of foods (AC#3: phytochemical extraction)';

COMMENT ON COLUMN phytochemicals.code IS 'Unique phytochemical code (e.g., BETA_CAROTENE)';
COMMENT ON COLUMN phytochemicals.name IS 'Human-readable name (e.g., Beta-carotene)';

COMMENT ON COLUMN food_phytochemicals.amount IS 'Phytochemical amount per 100g of food';
COMMENT ON COLUMN food_phytochemicals.unit IS 'Unit of measurement (g, mg, µg, %)';
COMMENT ON COLUMN food_phytochemicals.source IS 'Data source (USDA, PFAF, etc.)';
COMMENT ON COLUMN food_phytochemicals.extraction_date IS 'Date when this data was extracted from source';
