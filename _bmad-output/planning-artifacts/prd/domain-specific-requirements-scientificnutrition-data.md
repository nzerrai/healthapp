# Domain-Specific Requirements (Scientific/Nutrition Data)

healthapp opère dans le domaine **Scientific/Nutrition Data** avec complexité **High**, nécessitant rigueur académique et transparence méthodologique pour crédibilité scientifique.

## 1. Data Reproducibility & Validation

**REQ-SCI-001: Statistical Validation of Multi-Source Aggregation**

**Must-Have MVP** - Valider statistiquement l'agrégation multi-sources via analyse variance et cohérence.

**Implementation:**
- **Variance Analysis:** Calcul écart-type pour chaque nutriment agrégé (6 sources)
- **Cohérence Multi-Sources:** Target ≥90% aliments avec ≥3 sources concordantes (variance <10%)
- **Outlier Detection:** Flagging automatique valeurs aberrantes (>3 écarts-types)
- **Validation Report:** Section "Statistical Validation" dans exports CSV incluant:
  - Mean, median, std deviation par nutriment
  - Nb sources concordantes vs divergentes
  - Confidence interval (95%) par valeur agrégée

**Rationale:** Dr. Karim et Léa justifient méthodologie agrégation statistiquement rigoureuse pour publications Nature et mémoires académiques.

---

**REQ-SCI-002: Data Lineage Transparency**

**Must-Have MVP (Already Scoped)** - Traçabilité complète provenance données.

**Implementation:**
- Source exacte (Ciqual, USDA, CNF, CoFID, PFAF, Duke's)
- Méthodologie de mesure (ex: "USDA: HPLC chromatography 2024")
- Date extraction (format ISO 8601: 2026-02-07)
- Confidence score statique par source (Ciqual=90, USDA=85, etc.)
- Version release (v2026.01, v2026.02)

**Rationale:** Transparence scientifique exigée par reviewers Nature (Dr. Karim) et jurys académiques (Léa).

---

## 2. Data Quality & Accuracy Metrics

**REQ-SCI-003: Monthly Quality Report**

**Must-Have MVP** - Publier rapport qualité mensuel avec statistiques agrégation pour transparence scientifique.

**Implementation:**
- **Publication Format:** README.md auto-généré dans release GitHub (v2026.01, v2026.02)
- **Contenu Report:**
  - **Extraction Success Rate:** 6/6 sources extraites (target ≥95%)
  - **Dataset Coverage:** Nb aliments totaux par source
  - **Conflict Statistics:** Nb conflits détectés/résolus/non résolus, % cohérence multi-sources
  - **Data Freshness:** Date dernière extraction réussie par source
  - **Known Issues:** Liste limitations connues

**Example Output:**
```markdown
# healthapp Quality Report - Release v2026.02

# Extraction Summary
- Date: 2026-02-01
- Success Rate: 6/6 sources (100%)
- Total Foods: 15,782 (+234 vs v2026.01)

# Dataset Coverage by Source
- Ciqual (France): 15,234 foods
- USDA (USA): 8,456 foods
- CNF (Canada): 4,123 foods
- CoFID (UK): 3,892 foods
- PFAF (Plants): 1,456 plants
- Duke's (Phytochemicals): 892 compounds

# Data Quality Metrics
- Multi-Source Concordance: 92.3% (≥3 sources agreeing within 10%)
- Conflicts Detected: 1,247 (8.2% of nutrient values)
- Conflicts Resolved: 1,189 (95.4%)
- Conflicts Unresolved: 58 (4.6%) - flagged for manual review

# Known Limitations
- PFAF coverage: medicinal plants only
- Duke's: phytochemicals data incomplete for fruits
```

**Rationale:** Transparence scientifique + crédibilité académique + permet citations méthodologie validation.

---

## 3. Academic Citation & Peer Review Support

**REQ-SCI-005: Citation Mode Formats**

**Must-Have MVP (Already Scoped via Innovation #100)** - Génération citations académiques auto pour publications scientifiques.

**Implementation:**
- **Formats supportés:** APA, IEEE, Vancouver
- **Contenu citation:**
  - healthapp as source (ex: "healthapp v2026.02 (2026). Nutritional data aggregation platform.")
  - 6 sources sous-jacentes citées individuellement
  - Data lineage complet (méthodologie + date extraction)
- **Export:** Format texte + BibTeX (.bib) pour LaTeX

**Rationale:** Dr. Karim cite healthapp dans Nature, Léa dans mémoire Master 2.

---

## 4. Performance & Computational Requirements

**REQ-SCI-007: Query Performance for Research Workflows**

**Must-Have MVP (Performance already scoped)** - Performance adaptée workflows recherche (analyses batch, exports massifs).

**Implementation:**
- **Interactive Queries:** <500ms P95 pour UI web (Sophie, Nouredine)
- **Batch Exports:** CSV export 1,000 aliments <5s pour analyses statistiques (Léa R/Python)
- **API Rate Limits:** Pas de rate limiting pour beta-testeurs académiques en Phase 1
- **Computational Resources:** PostgreSQL optimisé (indexes B-tree + GIN) pour queries multi-sources complexes

**Rationale:** Léa exporte 1,800 valeurs en 3 minutes pour mémoire.

---
