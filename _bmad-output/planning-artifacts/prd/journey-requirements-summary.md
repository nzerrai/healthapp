# Journey Requirements Summary

Les 6 user journeys révèlent **4 capability areas critiques** pour healthapp MVP :

## 1. 🎨 **User-Facing Features (Web App)**
**Révélés par :** Sophie, Dr. Karim, Nouredine-utilisateur, Léa

- **UC-001**: Recherche simple aliments avec autocomplétion
- **UC-003**: Recherche phytochimiques avancée (composés bioactifs)
- **UC-006**: Comparaison side-by-side multi-aliments × multi-sources
- **UC-008**: Visualisations graphiques (radar charts)
- **UC-010**: Affichage divergences multi-sources avec alertes visuelles
- **UC-014**: Calculateur recettes nutritionnelles (ingrédients + quantités → totaux)
- **UC-023**: Data lineage complet (source + méthodologie + date + confidence)
- **UC-027**: Export CSV/PDF/Excel pour rapports et analyse stats
- **UC-029**: Gestion favoris (recettes, aliments fréquents)
- **Innovation #100**: Citation Mode (APA, IEEE, Vancouver)

## 2. 🔌 **API Platform (Developers)**
**Révélés par :** Alex

- **REST API Endpoints** : `/api/v1/foods`, `/api/v1/foods/compare`, `/api/v1/recipes/calculate`, `/api/v1/phytochemicals`, `/api/v1/conflicts`
- **Documentation** : OpenAPI 3.0 spec + exemples JavaScript/Python + Postman collection
- **Performance** : <500ms P95 response time
- **Versioning** : `/api/v1` stable, backward compatibility, changelog détaillé
- **Developer Experience** : Quick-start tutorial <30min, error handling standard HTTP, retry logic documentation
- **Uptime** : ≥99% avec public status page

## 3. ⚙️ **Operations & Infrastructure (DevOps)**
**Révélés par :** Nouredine-Admin

- **UC-OPS-001**: Monitoring proactif sources (script hebdomadaire, alertes)
- **UC-OPS-002**: Adapter versioning (current + legacy, migration graduelle)
- **UC-OPS-003**: Fallback priority (4/6 sources minimum, Ciqual + USDA socle)
- **UC-OPS-004**: Conflict Resolution Dashboard (admin investigation divergences)
- **UC-OPS-005**: Source Health Dashboard (status real-time par source)
- **Logging** : Spring Boot Actuator, logs JSON structurés
- **Retry Logic** : Exponential backoff rate limiting, timeout 30s max
- **Data Backup** : PostgreSQL snapshots quotidiens

## 4. 📊 **Data Quality & Validation (Core)**
**Révélés par :** Tous les journeys

- **Extraction Multi-Sources** : Spring Batch jobs 6 sources, scheduling mensuel, versioning releases (v2026.01, v2026.02, etc.)
- **Détection Conflits** : Algorithme >10% variance, table `conflicts` avec status resolved/unresolved
- **Data Lineage** : Source + méthodologie + date extraction + confidence score par valeur
- **Performance** : API <500ms P95, queries PostgreSQL <200ms P95, frontend load <2s P95
- **Uptime** : ≥99% API, 0 critical bugs bloquants

---
