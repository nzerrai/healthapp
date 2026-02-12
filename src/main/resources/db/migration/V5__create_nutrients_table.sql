-- Story 1.3: CIQUAL-ANSES Source Adapter
-- Create nutrients table to store unified nutrient taxonomy
-- AC#3: Persistence dans `foods` et `food_nutrients`

CREATE TABLE nutrients (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,           -- e.g., 'Protéines', 'Vitamine C'
    unit VARCHAR(20) NOT NULL,            -- e.g., 'g', 'mg', 'µg', 'kcal'
    infoods_code VARCHAR(20) UNIQUE,      -- INFOODS standard code (e.g., 'PROT', 'VITC', 'CA')
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Index on name for quick lookup
CREATE INDEX idx_nutrients_name ON nutrients(name);

-- Index on INFOODS code for mapping from data sources
CREATE INDEX idx_nutrients_infoods ON nutrients(infoods_code);

-- Comment on table
COMMENT ON TABLE nutrients IS 'Unified nutrient taxonomy - maps to INFOODS standard codes';
COMMENT ON COLUMN nutrients.infoods_code IS 'INFOODS (International Network of Food Data Systems) standard code';
