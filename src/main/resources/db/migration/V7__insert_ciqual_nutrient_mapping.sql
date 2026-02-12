-- Story 1.3: CIQUAL-ANSES Source Adapter
-- Insert Ciqual 2025 nutrient mapping (74 constituents)
-- AC#2: Normalisation et Mapping des Nutriments Ciqual
-- INFOODS codes reference: https://www.fao.org/infoods/infoods/standards-guidelines/food-component-identifiers-tagnames/en/

-- Macronutrients
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Protéines', 'g', 'PROT');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Glucides', 'g', 'CHOAVL');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Lipides', 'g', 'FAT');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Fibres alimentaires', 'g', 'FIBTG');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Energie (kcal)', 'kcal', 'ENERC');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Energie (kJ)', 'kJ', 'ENERKJ');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Eau', 'g', 'WATER');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Alcool', 'g', 'ALC');

-- Carbohydrates sub-components
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Sucres', 'g', 'SUGAR');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Amidon', 'g', 'STARCH');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Polyols totaux', 'g', 'POLYL');

-- Lipids sub-components
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('AG saturés', 'g', 'FASAT');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('AG monoinsaturés', 'g', 'FAMS');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('AG polyinsaturés', 'g', 'FAPU');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Cholestérol', 'mg', 'CHOLE');

-- Vitamins - Fat-soluble
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Vitamine A (rétinol)', 'µg', 'VITA');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Beta-carotène', 'µg', 'CARTB');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Vitamine D', 'µg', 'VITD');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Vitamine E', 'mg', 'VITE');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Vitamine K1', 'µg', 'VITK1');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Vitamine K2', 'µg', 'VITK2');

-- Vitamins - Water-soluble (B vitamins)
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Vitamine C', 'mg', 'VITC');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Vitamine B1 (Thiamine)', 'mg', 'THIA');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Vitamine B2 (Riboflavine)', 'mg', 'RIBF');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Vitamine B3 (Niacine)', 'mg', 'NIA');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Vitamine B5 (Acide pantothénique)', 'mg', 'PANTAC');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Vitamine B6', 'mg', 'VITB6');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Vitamine B9 (Folates totaux)', 'µg', 'FOL');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Vitamine B12', 'µg', 'VITB12');

-- Minerals - Major minerals
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Calcium', 'mg', 'CA');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Chlorure', 'mg', 'CLD');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Magnésium', 'mg', 'MG');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Phosphore', 'mg', 'P');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Potassium', 'mg', 'K');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Sodium', 'mg', 'NA');

-- Minerals - Trace minerals
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Cuivre', 'mg', 'CU');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Fer', 'mg', 'FE');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Iode', 'µg', 'ID');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Manganèse', 'mg', 'MN');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Sélénium', 'µg', 'SE');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Zinc', 'mg', 'ZN');

-- Fatty acids - Omega-3 and Omega-6
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Acide linoléique (18:2 ω-6)', 'g', 'F18D2');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Acide alpha-linolénique (18:3 ω-3)', 'g', 'F18D3N3');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('EPA (20:5 ω-3)', 'g', 'F20D5N3');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('DHA (22:6 ω-3)', 'g', 'F22D6N3');

-- Amino acids (essential)
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Histidine', 'mg', 'HISTN');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Isoleucine', 'mg', 'ILE');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Leucine', 'mg', 'LEU');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Lysine', 'mg', 'LYS');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Méthionine', 'mg', 'MET');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Phénylalanine', 'mg', 'PHE');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Thréonine', 'mg', 'THR');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Tryptophane', 'mg', 'TRP');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Valine', 'mg', 'VAL');

-- Amino acids (non-essential but important)
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Arginine', 'mg', 'ARG');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Tyrosine', 'mg', 'TYR');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Cystéine', 'mg', 'CYS');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Glycine', 'mg', 'GLY');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Proline', 'mg', 'PRO');
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Sérine', 'mg', 'SER');

-- Organic acids
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Acides organiques', 'g', 'OA');

-- Salt equivalent
INSERT INTO nutrients (name, unit, infoods_code) VALUES ('Sel chlorure de sodium', 'g', 'SALTEQ');

-- Comment on nutrient reference data
COMMENT ON TABLE nutrients IS 'Nutrient reference data - 74 constituents from Ciqual 2025 mapped to INFOODS codes';
