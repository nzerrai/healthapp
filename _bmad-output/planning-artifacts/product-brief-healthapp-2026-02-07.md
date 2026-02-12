---
stepsCompleted: [1, 2, 3, 4, 5]
inputDocuments:
  - '_bmad-output/planning-artifacts/analysis/brainstorming-session-2026-02-06.md'
  - '_bmad-output/planning-artifacts/project-essentials.md'
  - '_bmad-output/planning-artifacts/architecture-technique-aliments.md'
date: 2026-02-07
author: Nouredine
---

# Product Brief: healthapp

## Executive Summary

healthapp est une **plateforme unifiée de données alimentaires** qui agrège et harmonise 6 bases de données internationales de référence (Ciqual-ANSES France, USDA FoodData Central, Canadian Nutrient File, CoFID UK, Plants for a Future, Duke's Phytochemical Database) pour créer la source nutritionnelle la plus complète et transparente jamais construite.

Contrairement aux bases individuelles fragmentées ou aux agrégateurs commerciaux opaques, healthapp offre une **transparence totale sur la provenance des données**, une **détection proactive des conflits multi-sources**, et un accès unique aux **données phytochimiques** des plantes médicinales et herbes - le tout avec une **architecture moderne et extensible** basée sur Spring Boot, PostgreSQL, et React.

**Usage initial:** Personnel (Nouredine), avec potentiel d'ouverture publique en Phase 2+.

---

## Core Vision

### Problem Statement

Les données alimentaires sont actuellement **fragmentées, contradictoires, et difficiles d'accès**. Les nutritionnistes, chercheurs, et utilisateurs informés doivent manuellement consulter multiples bases de données (Ciqual pour la France, USDA pour les USA, PFAF pour les plantes médicinales), croiser les informations, et résoudre les contradictions - un processus qui prend **des heures par aliment** et génère de l'incertitude.

Aucune solution existante n'offre:
- **Agrégation multi-sources** avec traçabilité complète
- **Détection automatique des divergences** entre sources
- **Accès unifié** aux données nutritionnelles ET phytochimiques
- **Transparence** sur la méthodologie et la confiance des données

### Problem Impact

**Pour les nutritionnistes et chercheurs:**
- Perte de temps massive (3-5h/jour) sur cross-référencement manuel
- Impossibilité de comparer rapidement aliments avec données multi-sources
- Risque d'erreur en utilisant données d'une seule source biaisée géographiquement

**Pour les développeurs d'applications nutrition:**
- Complexité d'intégration de multiples APIs avec formats hétérogènes
- Maintenance cauchemardesque quand sources changent de format
- Aucune solution clé-en-main pour données phytochimiques

**Pour les utilisateurs finaux:**
- Données incomplètes (ex: apps nutrition ignorent données botaniques/médicinales)
- Confiance aveugle en une seule source sans possibilité de validation
- Manque de contexte sur qualité et provenance des informations

### Why Existing Solutions Fall Short

**Bases de données individuelles (Ciqual, USDA, CNF, etc.):**
- ✅ Données rigoureuses et méthodologiques
- ❌ Biais géographique (Ciqual = aliments français uniquement)
- ❌ Formats hétérogènes (CSV, API REST, JSON)
- ❌ Aucune couverture phytochimiques (sauf Duke's)
- ❌ Consultation manuelle fastidieuse

**Agrégateurs commerciaux (MyFitnessPal, Nutritionix):**
- ✅ Large couverture
- ❌ Sources opaques (impossible de tracer provenance)
- ❌ Données crowdsourcées non vérifiées mélangées avec données officielles
- ❌ Pas d'accès aux données brutes ou conflits
- ❌ Aucune donnée phytochimique

**Solutions DIY (scripts personnels):**
- ✅ Contrôle total
- ❌ Maintenance lourde à chaque changement de source
- ❌ Pas de détection automatique des conflits
- ❌ Pas d'UI évoluée pour exploitation
- ❌ Travail répété par chaque développeur

### Proposed Solution

healthapp résout ces problèmes via une **architecture moderne, robuste, et extensible** :

**Backend:**
- **Spring Boot + Spring Batch** pour orchestration des extractions de données
- **Fréquence:** Extractions mensuelles automatiques + déclenchement on-demand
- **6 sources simultanées** pour releases synchronisées versionnées (v2026.01, v2026.02, etc.)
- **PostgreSQL avec JSONB** pour stockage unifié flexible (7 tables: foods, nutrients, food_nutrients, phytochemicals, food_phytochemicals, conflicts, extraction_jobs)
- **REST API** exposant endpoints recherche, comparaison, calculs nutritionnels

**🛡️ Stratégie de Résilience des Sources**
- **Monitoring Proactif:** Script hebdomadaire vérifiant accessibilité des 6 sources
- **Adapter Versioning:** Maintien de 2 versions par adapter (current + legacy) pour migration graduelle si format source change
- **Fallback Priority:** Si source échoue, priorité à Ciqual (90% confiance) + USDA (85%) comme socle minimum viable
- **Source Health Dashboard:** Tableau simple (status.json) trackant dernière extraction réussie par source
- **Plan B Sources:** Documentation de 3 sources alternatives (OpenFoodFacts, Nutritionix, FatSecret) activables si PFAF/Duke's défaillent

**🌿 APIs Botaniques Complémentaires - Investigation 2026-02-12**

Suite à investigation approfondie, **4 APIs botaniques complémentaires** identifiées pour enrichir la couverture phytochimique et botanique de healthapp :

#### 🌱 **Perenual API** (Priorité #1 - Adoption Immédiate)
- **10,000+ espèces** avec données complètes (nom scientifique, famille, origine, toxicité, édibilité)
- **Guides de soins détaillés** : arrosage, lumière, taille, sol, propagation
- **Images haute qualité** avec licences Creative Commons
- **Cartes de rusticité** (hardiness zones) et données géographiques
- **Maladies et parasites** avec solutions intégrées
- **API REST moderne** avec documentation complète et exemples
- **Tarification :** Freemium (limites sur fonctionnalités premium)
- **Usage healthapp :** Complément PFAF/Duke's avec données plus structurées et images

#### 🌾 **Permapeople API** (Priorité #2 - Adoption Phase 2)
- **8,500+ plantes** focus permaculture et autosuffisance alimentaire
- **Données pratiques** : rusticité USDA, type de sol, hauteur, besoins eau/lumière
- **Édibilité et utilisations** : fruits, feuilles, racines, médicinales
- **Base communautaire** avec contributions et validations
- **API REST** avec authentification par clé et recherche full-text
- **Licence CC BY-SA 4.0** (libre d'utilisation avec attribution)
- **Accès :** Gratuit pour projets non-commerciaux (demande d'accès requise)
- **Usage healthapp :** Focus plantes comestibles et médicinales pour nutrition thérapeutique

#### 🌍 **GBIF API** (Priorité #3 - Distribution Géographique)
- **3.6 milliards d'occurrences** de biodiversité mondiale
- **API gratuite** pour données de distribution des espèces
- **Cartes de distribution** et données géographiques précises
- **Couverture mondiale** avec données historiques
- **Usage healthapp :** Enrichissement données géographiques et saisonnalité des plantes

#### ❓ **AG FARM API & Flora API** (Investigation Requise)
- **AG FARM API :** Non identifiée clairement (possiblement AgSquared/Conservis)
- **Flora API :** Non trouvée comme service dédié (GBIF/FloraWeb comme alternatives)
- **Action :** Investigation complémentaire requise avant adoption

**Stratégie d'Intégration :**
- **Phase 1 :** Perenual API pour enrichir données plantes existantes
- **Phase 2 :** Permapeople API pour spécialisation plantes médicinales/comestibles
- **Phase 3 :** GBIF pour données géographiques et distribution mondiale
- **Architecture :** Adaptateurs hexagonaux dédiés avec même pattern que sources actuelles
- **Synergie :** Combinaison Perenual (soins) + Permapeople (utilisations) + PFAF/Duke's (phytochimiques)

**⚡ Stratégie Performance PostgreSQL**
- **Indexes Ciblés:** Index B-tree sur `(food_id, nutrient_id)`, GIN index sur JSONB `nutritional_data`
- **Caching Redis:** Cache 1h pour requêtes fréquentes (recherche, comparaison top aliments)
- **Pagination Stricte:** Max 50 résultats par page, lazy loading pour détails nutriments
- **Query Optimization Baseline:** Toutes requêtes API <500ms sur dataset 15,000 aliments
- **Monitoring:** Slow query log PostgreSQL activé dès développement

**Frontend:**
- **React 18+ avec TypeScript** pour UI moderne et type-safe
- **Material-UI** pour composants cohérents
- **React Query** pour gestion d'état et caching API
- **4 Modes d'Interaction:**
  1. **Comparison Mode:** Tableaux side-by-side multi-aliments
  2. **Opposition Mode:** Mise en évidence divergences multi-sources
  3. **Combination Mode:** Calculateur nutritionnel de recettes
  4. **Synergies Mode (Phase 2):** Recommandations optimisation absorption nutriments

**Évolutivité:**
- **Phase 1 (MVP):** 6 sources, 9 cas d'usage Must-Have, 1 innovation (#100 Citation Mode)
- **Phase 2:** +4 innovations (#87, #90, #101, #86), +10 cas d'usage Should-Have, amélioration qualité données
- **Phase 3+:** Synergies nutritionnelles IA, visualisations immersives (#91 3D Universe), expansion communautaire

### Key Differentiators

**1. 🌍 Agrégation Multi-Sources Inédite**
- Seule plateforme combinant 4 bases nutritionnelles gouvernementales + 2 bases botaniques/médicinales
- Couverture géographique mondiale (France, USA, Canada, UK) + plantes médicinales

**2. 🔍 Transparence Totale sur Provenance**
- Data lineage complet : source exacte, date d'extraction, version release, méthodologie de mesure
- Confidence score statique par source (Ciqual=90, USDA=85, CNF=85, CoFID=80, PFAF=60, Duke's=70)
- **Innovation #100 (Citation Mode):** Citations académiques rigoureuses générées automatiquement

**3. ⚠️ Détection Proactive des Conflits Multi-Sources**
- Identification automatique des divergences >10% entre sources
- Table `conflicts` exposant contradictions pour investigation
- UI affichant alertes visuelles sur données divergentes (ex: "Ortie: Ciqual 4.1mg fer vs USDA 2.7mg - divergence 52%")

**4. 🔬 Couverture Unique Données Phytochimiques**
- Accès aux composés bioactifs (quercétine, lutéine, anthocyanes, etc.)
- Lien plantes médicinales ↔ propriétés nutritionnelles
- Différenciation vs apps nutrition grand public (focus calories/macros uniquement)

**5. 🏗️ Architecture Moderne et Extensible**
- API REST documentée pour intégration facile
- Releases versionnées mensuelles avec changelog
- Modèle de données JSONB flexible pour ajout de nouvelles sources sans migration lourde
- Stack technologique moderne (Spring Boot, PostgreSQL, React, TypeScript)

**6. 🚀 Roadmap Innovations Différenciatrices**
- **Phase 1:** Citation Mode (#100) - crédibilité académique
- **Phase 2:** Food Synergy Engine (#87), Food DNA Fingerprint (#90), Data Confidence Heatmap (#101), Nutrition Score AI (#86)
- **Phase 3:** 3D Nutrient Universe (#91) - gamification exploration nutritionnelle

**7. ✅ Quality Gates Intégrés**
- **Conflict Detection Automatique:** Tout écart >10% entre sources déclenche flag visible UI
- **Validation Pipeline:**
  1. Schema validation (Pydantic/TypeScript)
  2. Range validation (ex: protéines 0-100g/100g)
  3. Cross-source consistency check
- **Data Quality Score par Aliment:** Visible UI (ex: "Ortie: 5/6 sources, 92% cohérence")
- **Transparency by Default:** Toute valeur affichée montre source + date extraction

---

## Target Users

### Primary Users (Phase 1 MVP)

healthapp s'adresse à **quatre segments d'utilisateurs principaux** qui consultent directement la plateforme via l'interface React en Phase 1 :

#### 🏥 Professionnels Santé & Nutrition

**Profil Type : Sophie Mercier**
- Nutritionniste libérale, 38 ans, 12 ans d'expérience
- Cabinet privé + consultations visio
- Spécialisation nutrition thérapeutique (diabète, inflammations chroniques)
- 15-20 clients/semaine avec besoins nutritionnels variés

**Segments Représentés :**
- **Nutritionnistes libéraux** (segment primaire)
- **Médecins généralistes** prescrivant régimes thérapeutiques
- **Pharmaciens** conseillant compléments alimentaires
- **Coachs sportifs** optimisant nutrition athlètes

**Problème Actuel :**
- Perd 2-3h/jour à jongler entre Ciqual, USDA, et sites botaniques
- Impossible de citer sources fiables dans recommandations clients/patients
- Données contradictoires génèrent doutes et syndrome de l'imposteur

**Valeur healthapp :**
- **UC-006 (Comparaison Side-by-Side)** : Compare ortie vs épinards en 30 secondes au lieu de 2 heures
- **UC-010 (Analyse Divergence)** : Montre divergences entre sources avec transparence totale
- **Innovation #100 (Citation Mode)** : Génère citations académiques pour recommandations professionnelles
- **Transformation :** Consultation 1h → 15min recherche, 45min accompagnement client réel

---

#### 🔬 Chercheurs Académiques

**Profil Type : Dr. Karim Benali**
- Chercheur INRAE, 45 ans, Docteur en Nutrition
- Recherche sur phytochimiques et inflammation intestinale
- Publie 3-4 articles/an dans revues à comité de lecture

**Problème Actuel :**
- Données phytochimiques dispersées (Duke's obsolète, USDA incomplet)
- Impossible de comparer méthodologies de mesure entre sources
- 1 semaine/étude perdue à agréger données manuellement

**Valeur healthapp :**
- **UC-023 (Data Lineage)** : Traçabilité complète source + méthodologie + date extraction
- **Innovation #100 (Citation Mode)** : Citations APA/IEEE pour publications Nature
- **UC-003 (Recherche Phytochimiques)** : Accès unifié composés bioactifs
- **Transformation :** Crédibilité scientifique instantanée, gain temps massif sur collecte données

---

#### 🌿 Utilisateurs Éclairés / Passionnés Nutrition

**Profil Type : Nouredine**
- 40-50 ans, tech-savvy, autodidacte éclairé en nutrition
- Objectif : Optimiser nutrition personnelle via données scientifiques rigoureuses
- Intérêt : Plantes médicinales, phytochimiques, synergies nutritionnelles

**Problème Actuel :**
- Apps nutrition simplistes (comptage calories basique, 0 données botaniques)
- Doit croiser manuellement Ciqual + PFAF + Duke's pour ortie/pissenlit
- Aucun outil pour tester hypothèses nutritionnelles (ex: fer + vitamine C)

**Valeur healthapp :**
- **UC-014 (Calculateur Recette)** : Combine aliments pour totaux nutritionnels optimisés
- **UC-010 (Divergence Multi-Sources)** : Valide données via cohérence inter-sources
- **UC-003 (Recherche Phytochimiques)** : Explore propriétés médicinales plantes
- **Transformation :** De "chercheur frustré" à "utilisateur efficace" avec outil unifié personnel

---

#### 📚 Étudiants Nutrition / Diététique

**Profil Type : Léa Dubois**
- 24 ans, Master 2 Nutrition Humaine, Université Paris-Saclay
- Mémoire sur biodisponibilité du fer dans légumes verts
- Budget limité : 0€ pour outils payants

**Problème Actuel :**
- Limitée aux bases gratuites (Ciqual OK, USDA complexe, Duke's difficile)
- Prof demande comparaison multi-sources → travail manuel énorme
- Impossible de citer méthodologies rigoureuses sans accès payant

**Valeur healthapp :**
- **Innovation #100 (Citation Mode)** : Cite 6 sources officielles gratuitement dans mémoire
- **UC-008 (Visualisation Graphique)** : Radar charts pour comparaisons visuelles
- **UC-027 (Export CSV/Excel)** : Exporte données pour analyse statistique
- **Transformation :** De "étudiant limité" à "chercheur crédible" avec outils professionnels accessibles

---

### Secondary Users (Phase 1 MVP)

healthapp sert également des **utilisateurs indirects** qui accèdent aux données via l'API REST plutôt que l'interface utilisateur :

#### 💻 Développeurs d'Applications Nutrition

**Profil Type : Alex Chen**
- 32 ans, Full-Stack Developer
- Développe "NutriTrack Pro" (app mobile, 10k utilisateurs)
- Stack : React Native + Node.js backend

**Problème Actuel :**
- Intègre USDA API mais limité géographiquement (US foods uniquement)
- Maintenance cauchemardesque quand USDA change format API
- 0 accès données phytochimiques → feature requests clients ignorées

**Valeur healthapp :**
- **API REST documentée** : Endpoints `/api/v1/foods`, `/api/v1/foods/compare`, `/api/recipes/calculate`
- **Releases versionnées** : v2026.01, v2026.02 avec changelog et migrations progressives
- **Données mondiales + phytochimiques** : 1 API remplace 6 intégrations fragiles
- **Transformation :** De "1 API limitée" à "plateforme complète" sans maintenance lourde

**Use Cases API :**
- Recherche aliments : `GET /api/v1/foods?q=ortie&source=ciqual,usda`
- Comparaison : `POST /api/v1/foods/compare` (body: food_ids + nutrients)
- Calcul recette : `POST /api/v1/recipes/calculate` (body: ingredients + quantités)
- Conflits : `GET /api/v1/conflicts?food_code=X&status=unresolved`

---

### Future Users (Phase 2 Expansion B2C)

**Persona identifié pour expansion future** avec interface simplifiée dédiée :

#### 🛒 Consommateurs Grand Public

**Profil Type : Michèle Dubois**
- 42 ans, mère de 2 enfants (8 et 12 ans)
- Responsable RH, vit en banlieue parisienne
- Contexte : Fils diagnostiqué intolérant gluten + déficit fer

**Problème Actuel :**
- Passe soirées à googler "aliments riches en fer sans gluten"
- 10 sites contradictoires, impossible savoir qui est fiable
- MyFitnessPal donne chiffres mais ZÉRO source vérifiable

**Jobs-to-be-Done :**
- **Functional:** "Préparer goûter riche en fer sans gluten pour énergie devoirs"
- **Emotional:** Se sentir compétente comme maman, confiance dans choix, réduire anxiété santé enfant
- **Social:** Expliquer à grand-mère POURQUOI ortie > épinards avec preuves

**Besoins UX Spécifiques :**
- ❌ PAS tableaux 20 nutriments, PAS divergences techniques
- ✅ Interface ultra-simple : "Mon fils a besoin de fer. Quels aliments ?"
- ✅ Top 5 aliments avec visuels + portions concrètes ("1 bol = 4.1mg fer")

**Stratégie Phase 2 :**
- **healthapp Simple** (frontend simplifié) partageant même backend PostgreSQL
- **Acquisition via prescription** : Nutritionnistes (Sophie) recommandent à leurs clients (Michèle)
- **Modèle freemium** : Recherche gratuite + Premium (calculateur recettes, synergies)

---

### User Journeys

healthapp répond à **trois parcours utilisateur principaux** selon les besoins et profils :

#### 🔍 Journey 1 : Recherche & Comparaison Rapide

**Utilisateurs :** Professionnels Santé (Sophie), Passionnés (Nouredine)

**Étapes :**
1. **Discovery :** Recherche Google "comparateur aliments multi-sources" → healthapp
2. **Onboarding :** Inscription simple, tutorial 2min guidé sur UC-001 (Recherche Simple)
3. **Core Usage :**
   - Recherche "ortie" → Résultats de 3 sources affichés (Ciqual, PFAF, Duke's)
   - Clic "Comparer avec épinards" → UC-006 (Tableau side-by-side 20 nutriments)
   - Alerte divergence visible → UC-010 ("Ortie: Ciqual 4.1mg fer vs USDA 2.7mg - divergence 52%")
4. **Aha Moment :** "En 30 secondes, j'ai ce qui me prenait 2 heures de recherche manuelle !"
5. **Long-term :** Outil quotidien, export CSV pour rapports clients (UC-027), gestion favoris (UC-029)

**Fréquence d'usage :** Quotidienne (5-10 recherches/jour)

---

#### 📖 Journey 2 : Recherche Académique Rigoureuse

**Utilisateurs :** Chercheurs (Dr. Karim), Étudiants (Léa)

**Étapes :**
1. **Discovery :** Recommandation collègue chercheur / Professeur universitaire
2. **Onboarding :** Exploration méthodologies (UC-023: Data Lineage) pour valider rigueur scientifique
3. **Core Usage :**
   - Recherche phytochimiques → UC-003 ("Quels aliments contiennent quercétine >50mg/100g?")
   - Visualisation sources multiples → UC-026 (Agrégation Multi-Sources)
   - Export citation académique → Innovation #100 (Format APA/IEEE auto-généré)
4. **Aha Moment :** "Je peux citer healthapp dans publication Nature avec méthodologie complète !"
5. **Long-term :** Référence systématique dans publications, dataset de confiance pour recherches

**Fréquence d'usage :** Hebdomadaire (préparation études, rédaction articles)

---

#### 🔌 Journey 3 : Intégration API (Développeurs)

**Utilisateurs :** Développeurs apps (Alex)

**Étapes :**
1. **Discovery :** API marketplace / Developer forums / Documentation technique
2. **Onboarding :** Lecture documentation OpenAPI, génération clé API test gratuite
3. **Core Usage :**
   - Intégration endpoint `/api/v1/foods` dans backend Node.js
   - Tests performances : comparaison healthapp API vs USDA (latence, couverture)
   - Migration progressive utilisateurs vers nouvelles features (phytochimiques, comparaison)
4. **Aha Moment :** "1 API healthapp remplace mes 3 intégrations fragiles (USDA, Nutritionix, scripts maison) !"
5. **Long-term :** Upgrade plan payant (si modèle freemium Phase 2), support technique prioritaire

**Fréquence d'usage :** Continue (API calls 24/7 par app mobile)

---

## Success Metrics

healthapp sera considéré comme **un succès si tous les personas identifiés sont satisfaits ET si le MVP est utilisé quotidiennement** après 6 mois de développement. Cette section définit des critères mesurables, actionnables, et alignés avec cette vision.

### 🎯 Métriques Critiques de Réussite MVP

Ces **5 métriques non-négociables** doivent être validées pour considérer le MVP comme fonctionnel :

| # | Métrique Critique | Critère de Succès | Méthode de Mesure |
|---|-------------------|-------------------|-------------------|
| **1** | **Extraction Multi-Sources Complète** | 6 sources extraites avec succès mensuellement | Logs Spring Batch `extraction_jobs` table - status=SUCCESS pour 6/6 sources |
| **2** | **Qualité des Données - Conflits Résolus** | <5% de conflits non résolus | Requête SQL: `SELECT COUNT(*) FROM conflicts WHERE status='unresolved' / COUNT(*) FROM conflicts` |
| **3** | **Performance API Temps Réel** | Toutes requêtes API <500ms (P95) | Monitoring Spring Boot Actuator + logs requêtes lentes PostgreSQL |
| **4** | **Usage Personnel Quotidien** | Nouredine utilise healthapp minimum 3x/semaine | Analytics custom: log user_id actions (search, compare, calculate) |
| **5** | **Validation Beta-Testeurs Externes** | 5 beta-testeurs actifs utilisent régulièrement | Analytics: 5 user_ids distincts avec ≥2 sessions/semaine sur 4 semaines consécutives |

---

### 👥 User Success Metrics (Par Persona)

Chaque persona principal doit atteindre ses critères de valeur spécifiques :

#### 🏥 Sophie (Professionnels Santé & Nutrition)

**Critère de Succès :** Gain temps consultation + crédibilité professionnelle accrue

| Métrique | Baseline Actuel | Target MVP | Mesure |
|----------|-----------------|------------|---------|
| **Temps recherche nutritionnelle** | 2-3h/jour (manuel) | <15min/jour | Self-reported survey + Analytics (session duration) |
| **Utilisation Citation Mode** | N/A | ≥10 citations générées/semaine | Feature usage logs `citation_mode_clicks` |
| **Confiance recommandations** | 6/10 (données contradictoires) | 9/10 | Post-usage satisfaction survey (Likert scale) |

**Aha Moment :** "Je compare ortie vs épinards en 30 secondes au lieu de 2 heures"

---

#### 🔬 Dr. Karim (Chercheurs Académiques)

**Critère de Succès :** Crédibilité scientifique + gain temps recherche phytochimiques

| Métrique | Baseline Actuel | Target MVP | Mesure |
|----------|-----------------|------------|---------|
| **Temps collecte données phytochimiques** | 1 semaine/étude (manuel) | <2h | Self-reported + Feature usage (phytochemical searches) |
| **Utilisation Data Lineage** | N/A | 100% des exports incluent traçabilité | Analytics `data_lineage_requests` |
| **Citations académiques générées** | N/A | ≥3 citations APA/IEEE par article | Feature usage logs `export_citation_apa` |

**Aha Moment :** "Je peux citer healthapp dans publication Nature avec méthodologie complète !"

---

#### 🌿 Nouredine (Passionnés Nutrition)

**Critère de Succès :** Autonomie optimisation nutritionnelle + validation données multi-sources

| Métrique | Baseline Actuel | Target MVP | Mesure |
|----------|-----------------|------------|---------|
| **Fréquence d'utilisation** | Apps basiques quotidiennes | healthapp 3x/semaine minimum | Analytics user sessions |
| **Calculs recettes personnalisées** | 0 (impossible actuellement) | ≥2 recettes/semaine créées | Feature usage `recipe_calculator_saves` |
| **Exploration divergences multi-sources** | Manuelle (frustrante) | ≥5 consultations/semaine | Analytics `conflicts_viewed` |

**Aha Moment :** "De 'chercheur frustré' à 'utilisateur efficace' avec outil unifié personnel"

---

#### 📚 Léa (Étudiants Nutrition)

**Critère de Succès :** Crédibilité académique mémoire + accès gratuit données pro

| Métrique | Baseline Actuel | Target MVP | Mesure |
|----------|-----------------|------------|---------|
| **Sources citées dans mémoire** | 2-3 bases gratuites (Ciqual, USDA) | 6 sources via healthapp | Export citations count |
| **Exports CSV pour analyse stats** | Copier-coller manuel | ≥10 exports CSV | Feature usage `csv_export_clicks` |
| **Visualisations graphiques** | Excel manuel (limité) | ≥5 radar charts générés | Feature usage `chart_generated` |

**Aha Moment :** "Outils professionnels accessibles gratuitement pour mon mémoire universitaire"

---

### 🛡️ MVP Quality & Stability Metrics

Ces métriques garantissent la **robustesse et fiabilité** de la plateforme :

#### Data Quality

| Métrique | Target | Mesure |
|----------|--------|---------|
| **Taux d'extraction réussie** | ≥95% (6/6 sources mensuelles) | Spring Batch `job_execution` success rate |
| **Conflits détectés** | 100% des divergences >10% flaggées | Automated SQL check `conflicts` table |
| **Cohérence multi-sources** | ≥90% des aliments avec ≥3 sources concordantes | SQL query cross-source variance analysis |
| **Data freshness** | Données <30 jours (extractions mensuelles) | Metadata `extraction_date` tracking |

#### Performance

| Métrique | Target | Mesure |
|----------|--------|---------|
| **API Response Time (P95)** | <500ms | Spring Boot Actuator metrics |
| **Database Query Time (P95)** | <200ms | PostgreSQL slow query log |
| **Frontend Load Time (P95)** | <2s | Google Lighthouse / Analytics |
| **Cache Hit Rate (Redis)** | ≥70% pour recherches fréquentes | Redis `INFO stats` command |

#### Uptime & Reliability

| Métrique | Target | Mesure |
|----------|--------|---------|
| **API Uptime** | ≥99% | Uptime monitoring (UptimeRobot / Pingdom) |
| **Zero Critical Bugs** | 0 bug bloquant user journeys | GitHub Issues `label:critical` count |
| **Error Rate** | <1% requêtes API | API error logs / HTTP 5xx rate |

---

### 📊 Business Objectives

healthapp suit une stratégie de développement **Personnel → Beta-Testeurs → Phase 2 Public** avec objectifs clairs par phase :

#### Phase 1 : MVP Personnel + Beta (0-6 mois)

| Objectif | Target | Justification |
|----------|--------|---------------|
| **Usage personnel quotidien** | Nouredine utilise ≥3x/semaine après 3 mois | Validation "je construis ce que j'utilise moi-même" |
| **Beta-testeurs actifs** | 5 utilisateurs (Sophie, Dr. Karim, Léa, Alex + 1) utilisent régulièrement | Validation product-market fit multi-personas |
| **Dataset complet** | 15,000+ aliments agrégés (6 sources) | Baseline critique pour comparaisons multi-sources |
| **Innovation signature validée** | Citation Mode (#100) utilisé par chercheurs/étudiants | Différenciation académique prouvée |

#### Phase 2 : Readiness Public (6-12 mois)

| Objectif | Target | Justification |
|----------|--------|---------|
| **Scalability infrastructure** | API supportant 100 req/s sans dégradation | Préparation ouverture publique |
| **Documentation API complète** | OpenAPI spec + tutoriels développeurs | Facilitation adoption développeurs apps |
| **Quality gates production** | 100% tests automatisés, CI/CD pipeline | Fiabilité production-grade |
| **Roadmap innovations Phase 2** | 4 innovations (#87, #90, #101, #86) scoped | Maintien avance concurrentielle |

---

### 📈 Key Performance Indicators (KPIs) Dashboard

KPIs trackés **hebdomadairement** (réunion sprint) et **mensuellement** (release review) :

#### KPIs Hebdomadaires (Sprint Review)

| KPI | Métrique | Green Zone | Yellow Zone | Red Zone |
|-----|----------|------------|-------------|----------|
| **Development Velocity** | Story points completed | ≥80% sprint capacity | 60-79% | <60% |
| **Test Coverage** | % code covered | ≥80% | 70-79% | <70% |
| **Bug Backlog** | Open bugs count | <5 | 5-10 | >10 |
| **API Performance** | P95 response time | <300ms | 300-500ms | >500ms |

#### KPIs Mensuels (Release Review)

| KPI | Métrique | Mois 1-3 Target | Mois 4-6 Target | Mois 7-12 Target |
|-----|----------|-----------------|-----------------|------------------|
| **Sources extraites** | # successful extractions | 4/6 sources | 6/6 sources | 6/6 sources + automation |
| **Active users** | Monthly active users | Nouredine (1) | +3 beta-testeurs | +5 beta-testeurs |
| **Dataset size** | # aliments totaux | 5,000 | 10,000 | 15,000+ |
| **API calls** | Total monthly calls | 100 (personnel) | 1,000 (beta) | 5,000 (usage régulier) |
| **Features shipped** | Must-Have use cases | 3/9 | 6/9 | 9/9 + Citation Mode |

---

### ⏱️ Success Definition By Timeframe

Critères de validation de réussite par jalon temporel :

#### ✅ Mois 3 : MVP Baseline Functional

**Définition :** healthapp est utilisable par Nouredine pour usage personnel quotidien.

- ✅ 4/6 sources extraites (Ciqual, USDA, CNF, CoFID minimum)
- ✅ Backend Spring Boot + PostgreSQL déployé localement
- ✅ Frontend React avec 3 use cases critiques : UC-001 (Recherche), UC-006 (Comparaison), UC-010 (Divergence)
- ✅ API REST endpoints `/foods`, `/foods/compare` fonctionnels (<1s response)
- ✅ Nouredine utilise 2x/semaine minimum pour recherches personnelles

**Critère de réussite :** "Je ne retourne plus sur Ciqual/USDA manuellement."

---

#### ✅ Mois 6 : MVP Mature + Beta-Testeurs

**Définition :** healthapp est prêt pour 5 beta-testeurs externes multi-personas.

- ✅ 6/6 sources extraites mensuellement automatiquement (Spring Batch scheduling)
- ✅ 9/9 use cases Must-Have implémentés
- ✅ Innovation #100 (Citation Mode) fonctionnelle pour chercheurs/étudiants
- ✅ Performance <500ms P95 sur dataset 15,000 aliments
- ✅ Nouredine utilise 3x/semaine + 5 beta-testeurs actifs (≥2 sessions/semaine chacun)

**Critère de réussite :** "5 personnes autour de moi l'utilisent activement et me donnent du feedback positif."

---

#### ✅ Mois 12 : Phase 2 Readiness (Public Launch Preparation)

**Définition :** healthapp est prêt pour ouverture publique (si décision stratégique prise).

- ✅ Infrastructure scalable (API 100 req/s, monitoring 24/7)
- ✅ Documentation complète (OpenAPI, tutoriels développeurs)
- ✅ 4 innovations Phase 2 (#87 Synergies, #90 DNA Fingerprint, #101 Confidence Heatmap, #86 Nutrition Score AI) scoped et roadmap définie
- ✅ Feedback beta-testeurs intégré (satisfaction ≥8/10)
- ✅ CI/CD pipeline + tests automatisés (0 régression)

**Critère de réussite :** "Je pourrais ouvrir healthapp au public demain sans honte technique ou UX."

---

### 🎯 North Star Metric

**Principe directeur :** healthapp est un **succès si Nouredine l'utilise quotidiennement après 6 mois ET que 5 personnes autour de lui l'utilisent activement.**

Cette métrique capture :
- ✅ **Validation personnelle** : L'outil résout le problème réel de son créateur
- ✅ **Product-Market Fit multi-personas** : Chercheurs, étudiants, professionnels, développeurs trouvent de la valeur
- ✅ **Qualité technique** : Performance, stabilité, et UX suffisantes pour usage quotidien exigeant
- ✅ **Différenciation** : Valeur unique vs solutions existantes (sinon retour à Ciqual/USDA)

**Mesure pragmatique :** À Mois 6, poser ces 2 questions :
1. "Est-ce que j'utilise healthapp 3x/semaine minimum depuis 4 semaines consécutives ?"
2. "Est-ce que 5 beta-testeurs distincts ont utilisé healthapp ≥2x/semaine sur les 4 dernières semaines ?"

Si **OUI** aux 2 questions → **MVP SUCCESS** → Go Phase 2 (innovations + public).
Si **NON** → Pivot/Fix basé sur root cause analysis avant Phase 2.

---

## MVP Scope

### Core Features (Must-Have Phase 1)

Le MVP healthapp se concentre sur **9 use cases essentiels** qui résolvent le problème core : donner accès unifié et transparent aux données alimentaires multi-sources avec détection proactive des conflits.

#### 🔧 Backend / Data Pipeline

**1. Extraction Multi-Sources Automatisée**
- **UC-001 : Extraction Batch Mensuelle**
  - Spring Batch jobs pour 6 sources (Ciqual, USDA, CNF, CoFID, PFAF, Duke's)
  - Scheduling automatique mensuel + déclenchement on-demand
  - Versioning releases (v2026.01, v2026.02, etc.)
  - Logs détaillés dans table `extraction_jobs`

**2. Stockage Unifié PostgreSQL**
- Schéma 7 tables : `foods`, `nutrients`, `food_nutrients`, `phytochemicals`, `food_phytochemicals`, `conflicts`, `extraction_jobs`
- JSONB flexible pour métadonnées hétérogènes
- Indexes optimisés (B-tree, GIN) pour requêtes <500ms

**3. Détection Conflits Multi-Sources**
- **UC-010 : Détection Automatique Divergences**
  - Algorithme seuil >10% variance entre sources
  - Table `conflicts` avec status (resolved/unresolved)
  - Alertes visuelles UI pour divergences critiques

**4. REST API Endpoints Critiques**
- `GET /api/v1/foods` : Recherche aliments (query, filtres sources)
- `POST /api/v1/foods/compare` : Comparaison multi-aliments
- `POST /api/v1/recipes/calculate` : Calcul nutritionnel recettes
- `GET /api/v1/conflicts` : Liste conflits détectés
- **Performance target** : <500ms P95, <200ms queries PostgreSQL

---

#### 🎨 Frontend / User Interface (React)

**5. UC-001 : Recherche Simple Aliments**
- Barre recherche avec autocomplétion
- Filtrage par source (Ciqual, USDA, etc.)
- Affichage résultats avec data lineage (source + date extraction)

**6. UC-006 : Comparaison Side-by-Side Multi-Aliments**
- Tableau comparatif jusqu'à 4 aliments simultanés
- 20+ nutriments affichés (protéines, fer, vitamines, etc.)
- Highlighting divergences visuelles (couleurs rouge/orange)

**7. UC-010 : Affichage Divergences Multi-Sources**
- Alertes visuelles : "⚠️ Ortie : Ciqual 4.1mg fer vs USDA 2.7mg - divergence 52%"
- Liste conflits non résolus accessibles
- Méthodologie source explicite pour investigation

**8. UC-014 : Calculateur Recettes Nutritionnelles**
- Interface ajout ingrédients + quantités
- Calcul totaux nutritionnels automatiques
- Export résultats (CSV, PDF)

**9. Innovation #100 : Citation Mode**
- Génération citations académiques auto (APA, IEEE, Vancouver)
- Data lineage complet : source, méthodologie, date extraction
- Export formaté pour publications scientifiques

---

### Out of Scope for MVP (Phase 2+)

Pour livrer le MVP en **6 mois** et éviter le scope creep, les fonctionnalités suivantes sont **explicitement reportées à Phase 2** :

#### ❌ Innovations Avancées IA (Phase 2 - Mois 6-12)
- **Innovation #87 : Food Synergy Engine** (recommandations optimisation absorption nutriments - ex: fer + vitamine C)
- **Innovation #90 : Food DNA Fingerprint** (visualisation identité nutritionnelle unique aliment)
- **Innovation #101 : Data Confidence Heatmap** (visualisation confiance par nutriment/source)
- **Innovation #86 : Nutrition Score AI** (scoring santé multi-critères)

#### ❌ Interface B2C Simplifiée (Phase 2)
- Mode consommateur pour Michèle (persona Phase 2)
- UI ultra-simplifiée "Mon fils a besoin de fer. Quels aliments ?"
- Top 5 recommandations avec visuels + portions concrètes
- Modèle freemium (recherche gratuite + Premium)

#### ❌ Visualisations Avancées (Phase 3+)
- **Innovation #91 : 3D Nutrient Universe** (gamification exploration nutritionnelle)
- Radar charts complexes multi-dimensions
- Dashboards personnalisés utilisateurs

#### ❌ Features Communautaires (Phase 3+)
- Partage recettes entre utilisateurs
- Commentaires/reviews aliments
- API publique avec rate limiting et quotas

**Rationale :** Phase 1 MVP valide **hypothèse core** (agrégation multi-sources + transparence + détection conflits). Innovations IA et B2C nécessitent MVP robuste comme fondation.

---

### MVP Success Criteria (Go/No-Go Phase 2)

Le MVP est considéré **RÉUSSI** si à **Mois 6**, les 3 critères suivants sont validés :

#### ✅ Critère 1 : Technical Readiness
- 6/6 sources extraites mensuellement automatiquement (≥95% success rate)
- 9/9 use cases Must-Have fonctionnels sans bugs critiques
- Performance <500ms P95 sur dataset 15,000 aliments
- <5% conflits non résolus

**Mesure :** Automated tests suite + monitoring Spring Boot Actuator

---

#### ✅ Critère 2 : User Validation (North Star Metric)
- **Nouredine** utilise healthapp ≥3x/semaine depuis 4 semaines consécutives
- **5 beta-testeurs** (Sophie, Dr. Karim, Léa, Alex + 1) utilisent ≥2x/semaine

**Mesure :** Analytics user sessions + Self-reported surveys

**Question décisive :** "Est-ce que je retourne encore sur Ciqual/USDA manuellement ?"
- Si **NON** → MVP crée valeur réelle
- Si **OUI** → Pivot nécessaire (missing features ou UX inadéquate)

---

#### ✅ Critère 3 : Innovation Signature Validée
- **Citation Mode (#100)** utilisé par chercheurs (Dr. Karim) et étudiants (Léa)
- ≥10 citations générées/semaine collectivement
- Feedback qualitatif : "Je peux citer healthapp dans mes publications"

**Mesure :** Feature usage logs `citation_mode_exports`

**Rationale :** Citation Mode est le différenciateur académique vs apps nutrition basiques. Sa validation prouve credibility scientifique.

---

**Decision Point Mois 6 :**
- Si **3/3 critères validés** → **GO Phase 2** (4 innovations IA + scalabilité + B2C)
- Si **2/3 critères validés** → Améliorer MVP 3 mois supplémentaires
- Si **<2/3 critères validés** → Root cause analysis + Pivot potentiel

---

### Future Vision (Phase 2-3+)

Si healthapp est un **succès massif**, voici la roadmap long-terme inspirante :

#### 🚀 Phase 2 : Intelligence & Scalabilité (Mois 6-12)

**Objectif :** Transformer healthapp de "base de données unifiée" à "assistant nutrition intelligent"

**4 Innovations IA :**
1. **Food Synergy Engine (#87)** : Recommandations combinaisons aliments optimisant absorption (ex: "Ajouter poivron rouge +48% absorption fer ortie")
2. **Food DNA Fingerprint (#90)** : Visualisation radar identité nutritionnelle unique (ex: "Ortie = High Iron + High Silica + Moderate Protein")
3. **Data Confidence Heatmap (#101)** : Carte thermique montrant confiance par nutriment (vert=6 sources concordantes, rouge=1 source seule)
4. **Nutrition Score AI (#86)** : Scoring santé multi-critères (densité nutritionnelle, anti-inflammatoire, alcalinisant, etc.)

**Scalabilité Infrastructure :**
- API supportant 100 req/s (vs 10 req/s MVP)
- Monitoring 24/7 (Prometheus + Grafana)
- CI/CD pipeline complet (GitHub Actions + tests automatisés)
- Documentation API OpenAPI + tutoriels développeurs

**Expansion B2C :**
- Interface "healthapp Simple" pour consommateurs (Michèle)
- Acquisition via prescription nutritionnistes (Sophie recommande à ses clients)
- Modèle freemium : Recherche gratuite + Premium €4.99/mois (calculateur, synergies, export)

---

#### 🌍 Phase 3+ : Ecosystem & Gamification (Année 2+)

**Objectif :** Devenir la plateforme référence mondiale nutrition data + communauté

**Expansion Géographique :**
- +10 sources internationales (Australie, Japon, Brésil, Inde)
- Multilingual support (EN, FR, ES, DE)
- 100,000+ aliments dataset

**Gamification & Engagement :**
- **3D Nutrient Universe (#91)** : Exploration immersive type "carte des étoiles" pour découvrir aliments riches en nutriments cibles
- Challenges nutrition ("Fer Challenge : atteindre 18mg/jour pendant 7 jours")
- Badges & achievements (ex: "Data Explorer : 100 comparaisons effectuées")

**API Ecosystem :**
- Marketplace apps partenaires (apps nutrition, IoT cuisine, wearables)
- Webhooks pour notifications temps réel (nouvelles extractions, conflits résolus)
- Developer community avec hackathons & grants

**Business Model Mature :**
- Freemium B2C (€4.99/mois Premium)
- API Developers (€49/mois Pro, €199/mois Enterprise)
- Licensing B2B (nutritionnistes, institutions académiques)

---

**Vision Inspirante 3 Ans :**
"healthapp devient la **référence mondiale** pour données alimentaires transparentes, utilisé par 100,000+ professionnels santé, chercheurs, développeurs, et passionnés nutrition. La plateforme qui a **démocratisé l'accès à la rigueur scientifique nutritionnelle**."

---
