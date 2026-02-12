# Product Scope

## MVP - Minimum Viable Product (Phase 1 - 6 mois)

Le MVP healthapp se concentre sur **9 use cases essentiels Web App + API REST complète** validant l'hypothèse core : agrégation multi-sources transparente avec détection conflits.

### 🔧 Backend / Data Pipeline

**1. Extraction Multi-Sources Automatisée**
- **UC-001: Extraction Batch Mensuelle**
  - Spring Batch jobs pour 6 sources (Ciqual, USDA, CNF, CoFID, PFAF, Duke's)
  - Scheduling automatique mensuel + déclenchement on-demand
  - Versioning releases (v2026.01, v2026.02, etc.)
  - Logs détaillés dans table `extraction_jobs`

**2. Stockage Unifié PostgreSQL**
- Schéma 7 tables: `foods`, `nutrients`, `food_nutrients`, `phytochemicals`, `food_phytochemicals`, `conflicts`, `extraction_jobs`
- JSONB flexible pour métadonnées hétérogènes
- Indexes optimisés (B-tree, GIN) pour requêtes <500ms

**3. Détection Conflits Multi-Sources**
- **UC-010: Détection Automatique Divergences**
  - Algorithme seuil >10% variance entre sources
  - Table `conflicts` avec status (resolved/unresolved)
  - Alertes visuelles UI + API endpoint pour divergences critiques

**4. REST API Endpoints Critiques (API Platform Core)**
- `GET /api/v1/foods`: Recherche aliments (query, filtres sources)
- `POST /api/v1/foods/compare`: Comparaison multi-aliments
- `POST /api/v1/recipes/calculate`: Calcul nutritionnel recettes
- `GET /api/v1/conflicts`: Liste conflits détectés
- `GET /api/v1/phytochemicals`: Recherche composés bioactifs
- **Documentation:** OpenAPI 3.0 spec complète + exemples JavaScript/Python
- **Performance target:** <500ms P95, <200ms queries PostgreSQL
- **Versioning:** /api/v1 avec backward compatibility garantie

---

### 🎨 Frontend / User Interface (React)

**5. UC-001: Recherche Simple Aliments**
- Barre recherche avec autocomplétion
- Filtrage par source (Ciqual, USDA, etc.)
- Affichage résultats avec data lineage (source + date extraction)

**6. UC-006: Comparaison Side-by-Side Multi-Aliments**
- Tableau comparatif jusqu'à 4 aliments simultanés
- 20+ nutriments affichés (protéines, fer, vitamines, etc.)
- Highlighting divergences visuelles (couleurs rouge/orange)

**7. UC-010: Affichage Divergences Multi-Sources**
- Alertes visuelles: "⚠️ Ortie: Ciqual 4.1mg fer vs USDA 2.7mg - divergence 52%"
- Liste conflits non résolus accessibles
- Méthodologie source explicite pour investigation

**8. UC-014: Calculateur Recettes Nutritionnelles**
- Interface ajout ingrédients + quantités
- Calcul totaux nutritionnels automatiques
- Export résultats (CSV, PDF)

**9. Innovation #100: Citation Mode**
- Génération citations académiques auto (APA, IEEE, Vancouver)
- Data lineage complet: source, méthodologie, date extraction
- Export formaté pour publications scientifiques

---

## Growth Features (Post-MVP - Phase 2, 6-12 mois)

Fonctionnalités **explicitement reportées à Phase 2** pour livrer MVP en 6 mois :

### 🤖 Innovations Avancées IA
- **Innovation #87: Food Synergy Engine** - Recommandations optimisation absorption nutriments (ex: fer + vitamine C)
- **Innovation #90: Food DNA Fingerprint** - Visualisation identité nutritionnelle unique aliment
- **Innovation #101: Data Confidence Heatmap** - Visualisation confiance par nutriment/source
- **Innovation #86: Nutrition Score AI** - Scoring santé multi-critères

### 🌐 Expansion B2C
- Interface "healthapp Simple" pour consommateurs (persona Michèle - future)
- UI ultra-simplifiée "Mon fils a besoin de fer. Quels aliments ?"
- Top 5 recommandations avec visuels + portions concrètes
- Modèle freemium (recherche gratuite + Premium €4.99/mois)

### 📊 Visualisations Avancées
- Radar charts complexes multi-dimensions
- Dashboards personnalisés utilisateurs
- Export formats avancés (JSON, GraphQL)

### 🔌 API Platform Maturity
- SDK officiels (JavaScript npm package, Python pip package)
- Rate limiting et quotas (tiers gratuit vs payant)
- Webhooks pour notifications temps réel
- Sandbox environment développeurs

**Rationale:** Phase 1 MVP valide hypothèse core. Innovations IA et B2C nécessitent MVP robuste comme fondation.

---

## Vision (Future - Phase 3+, Année 2+)

Si healthapp est un **succès massif**, roadmap long-terme inspirante :

### 🌍 Expansion Géographique & Dataset
- +10 sources internationales (Australie, Japon, Brésil, Inde)
- Multilingual support (EN, FR, ES, DE)
- 100,000+ aliments dataset

### 🎮 Gamification & Engagement
- **Innovation #91: 3D Nutrient Universe** - Exploration immersive type "carte des étoiles"
- Challenges nutrition ("Fer Challenge: atteindre 18mg/jour pendant 7 jours")
- Badges & achievements (ex: "Data Explorer: 100 comparaisons effectuées")

### 🏢 API Ecosystem & Business Model
- Marketplace apps partenaires (apps nutrition, IoT cuisine, wearables)
- Developer community avec hackathons & grants
- **Business Model Mature:**
  - Freemium B2C (€4.99/mois Premium)
  - API Developers (€49/mois Pro, €199/mois Enterprise)
  - Licensing B2B (nutritionnistes, institutions académiques)

### 👥 Features Communautaires
- Partage recettes entre utilisateurs
- Commentaires/reviews aliments vérifiés
- Crowdsourcing données locales (marchés fermiers, aliments régionaux)

**Vision Inspirante 3 Ans:**
"healthapp devient la **référence mondiale** pour données alimentaires transparentes, utilisé par 100,000+ professionnels santé, chercheurs, développeurs, et passionnés nutrition. La plateforme qui a **démocratisé l'accès à la rigueur scientifique nutritionnelle**."

---
