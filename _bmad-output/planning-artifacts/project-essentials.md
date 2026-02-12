# Project Essentials - FoodData Unification Platform

**Date:** 2026-02-07
**Source:** Brainstorming Session 2026-02-06 (85 idées)
**Objectif:** Document ultra-condensé pour agents BMAD (max 200 lignes)

---

## Vision & Scope

**Objectif:** Application de recensement exhaustif des aliments (fruits, légumes, herbes, plantes) dans une base de données unifiée, alimentée par sources publiques Open Data.

**Usage:** Personnel uniquement (pas de publication)

**MVP Phase 1 - Scope:**
- **4 bases nutritionnelles**: Ciqual-ANSES (FR), USDA FoodData Central (US), Canadian Nutrient File (CA), UK CoFID (UK)
- **2 bases botaniques**: Plants for the Future, Duke's Phytochemical Database
- **Total**: 6 sources de données

---

## Architecture MVP Simplifiée

### Stack Technique

**Backend:** Python (FastAPI recommandé) ou Node.js (Express)
**Base de données:** PostgreSQL avec JSONB (pas de polyglot persistence en MVP)
**API:** REST simple (3 endpoints: `/foods`, `/foods/{id}`, `/sources`)
**Orchestration:** GitHub Actions ou scripts Python + cron (pas Airflow)
**Monitoring:** Fichier `status.json` + logs
**Tests:** 5 tests essentiels par adapter minimum

### Architecture Simplifiée (3 couches MVP)

```
1. Ingestion Layer
   - Adapter Template générique
   - 6 configurations JSON (1 par source)
   - Data sampling (100 aliments/source pour dev)

2. Storage Layer
   - PostgreSQL unique avec JSONB
   - Schema: foods table + metadata table
   - Lineage: source_name, source_record_id, ingestion_timestamp

3. API Layer
   - REST endpoints simples
   - Filtrage par confidence score (statique)
   - Réponse JSON standardisée
```

---

## Décisions Architecturales Clés

### 1. Source Adapter Template (Idée #72)
- Créer UN template générique d'adapter
- Instancier 6 fois avec configs JSON différentes
- Évite duplication de code
- Pattern: Strategy + Factory

### 2. Vertical Slice Strategy (Idée #79)
**Séquence de développement:**
1. Ciqual-ANSES end-to-end (adapter → DB → API → tests)
2. USDA end-to-end
3. CNF Canada end-to-end
4. CoFID UK end-to-end
5. Plants for the Future end-to-end
6. Duke's Phytochemical end-to-end

**Bénéfice:** Valeur livrée à chaque étape, validation architecture progressive

### 3. Confidence Score Statique (Idée #80)
Scores fixes par source:
- Ciqual-ANSES: 90
- USDA FoodData Central: 85
- Canadian Nutrient File: 85
- UK CoFID: 80
- Plants for the Future: 70
- Duke's Phytochemical: 75

### 4. Simple Conflict Logger (Idée #73)
- Détection de divergences >10% entre sources
- Logging en CSV (pas de résolution automatique)
- Revue manuelle ultérieure
- N'empêche pas l'ingestion

### 5. Botanical Data As Metadata (Idée #84)
- Données botaniques = annotations optionnelles sur aliments nutritionnels
- Lien via nom botanique (champ `botanical_name`)
- Pas d'unification forcée de schémas incompatibles

---

## Schéma de Données Minimal

### Table: foods

```sql
CREATE TABLE foods (
  id SERIAL PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  botanical_name VARCHAR(255),
  category VARCHAR(100),

  -- Données nutritionnelles (JSONB flexible)
  nutritional_data JSONB,

  -- Métadonnées
  source_name VARCHAR(100) NOT NULL,
  source_record_id VARCHAR(255) NOT NULL,
  confidence_score INTEGER DEFAULT 70,
  ingestion_timestamp TIMESTAMP DEFAULT NOW(),

  -- Index
  UNIQUE(source_name, source_record_id)
);

CREATE INDEX idx_foods_name ON foods(name);
CREATE INDEX idx_foods_botanical ON foods(botanical_name);
CREATE INDEX idx_foods_source ON foods(source_name);
CREATE INDEX idx_foods_nutritional_data ON foods USING gin(nutritional_data);
```

### Table: ingestion_status

```sql
CREATE TABLE ingestion_status (
  id SERIAL PRIMARY KEY,
  source_name VARCHAR(100) NOT NULL,
  started_at TIMESTAMP,
  completed_at TIMESTAMP,
  records_processed INTEGER DEFAULT 0,
  records_success INTEGER DEFAULT 0,
  records_errors INTEGER DEFAULT 0,
  error_log TEXT,
  status VARCHAR(50) DEFAULT 'pending'
);
```

---

## Configuration des Sources

### Ciqual-ANSES (FR)
- **URL**: https://ciqual.anses.fr/
- **Format**: CSV/Excel
- **Records**: 3,484 aliments
- **Fréquence**: Mensuelle

### USDA FoodData Central (US)
- **URL**: https://fdc.nal.usda.gov/
- **API**: Oui (REST)
- **Format**: JSON
- **Records**: ~300k
- **Fréquence**: Hebdomadaire

### Canadian Nutrient File (CA)
- **URL**: https://food-nutrition.canada.ca/
- **API**: Oui
- **Format**: JSON
- **Records**: 5,690 aliments, 152 nutriments
- **Fréquence**: Trimestrielle

### UK CoFID (UK)
- **URL**: https://www.gov.uk/government/publications/composition-of-foods-integrated-dataset-cofid
- **Format**: Excel
- **Records**: 3,000+ aliments
- **Fréquence**: Annuelle

### Plants for the Future
- **URL**: https://pfaf.org/
- **Format**: Web scraping ou API
- **Records**: 7,000 plantes
- **Type**: Base botaniques/comestibles

### Duke's Phytochemical Database
- **URL**: https://phytochem.nal.usda.gov/
- **Format**: Web scraping
- **Records**: 50,000 plantes
- **Type**: Données phytochimiques

---

## Implémentation avec Agents BMAD

### Workflow Recommandé

1. **Product Brief** (`bmad:bmm:workflows:create-product-brief`)
   - Input: brainstorming-session-2026-02-06.md + project-essentials.md
   - Output: product-brief.md

2. **PRD** (`bmad:bmm:workflows:prd`)
   - Input: product-brief.md
   - Output: prd.md

3. **Architecture** (`bmad:bmm:workflows:create-architecture`)
   - Input: prd.md
   - Agent: bmad:bmm:agents:architect
   - Output: architecture.md + architecture-decisions.md

4. **Epics & Stories** (`bmad:bmm:workflows:create-epics-and-stories`)
   - Input: prd.md + architecture.md
   - Agent: bmad:bmm:agents:sm
   - Output: epics/story-*.md (15-20 stories estimées)

5. **Développement** (`bmad:bmm:workflows:dev-story`)
   - Agent: bmad:bmm:agents:dev
   - Vertical slice par source
   - Tests par bmad:bmm:agents:qa

### Stories Estimées (MVP Phase 1)

1. Setup projet + PostgreSQL + migrations
2. Source Adapter Template (générique)
3. Adapter Ciqual-ANSES (config + tests)
4. Adapter USDA (config + tests)
5. Adapter CNF Canada (config + tests)
6. Adapter CoFID UK (config + tests)
7. Adapter Plants for the Future (config + tests)
8. Adapter Duke's Phytochemical (config + tests)
9. Simple Conflict Logger
10. API REST (3 endpoints)
11. GitHub Actions workflows (ingestion schedulée)
12. Documentation API + README
13. Tests d'intégration end-to-end
14. Monitoring (status.json + logs)
15. Déploiement local + instructions

**Durée estimée:** 6-10 semaines (avec agents BMAD)

---

## Contraintes Critiques

### Contraintes Légales
- ✅ RGPD: Pas de données personnelles
- ✅ ODbL: Non applicable (usage personnel, pas de publication)
- ✅ Attribution: Respecter licences des sources

### Contraintes Techniques
- Budget contexte agents BMAD: utiliser project-context.md
- Data sampling obligatoire pour dev rapide
- PostgreSQL seul (pas multi-DB en MVP)

### Contraintes Opérationnelles
- Ingestion: Quotidienne ou hebdomadaire (pas temps réel)
- Maintenance: Solo avec agents BMAD
- Coûts: Minimaux (infrastructure locale ou cloud gratuit)

---

## Phase 2 (Post-MVP)

Fonctionnalités à ajouter après validation MVP:
- Triple-Source Validator intelligent
- Confidence Score dynamique avec temporal decay
- GraphQL API
- ML-based deduplication
- Dashboard monitoring
- Sources supplémentaires (FAO/INFOODS, FooDB, Tropicos, etc.)

---

**Document prêt pour agents BMAD - 198 lignes**
