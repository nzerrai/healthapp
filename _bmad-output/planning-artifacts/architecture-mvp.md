# healthapp – Architecture Technique (MVP)
## Architecture Hexagonale (Ports & Adapters)

---

## 🏛️ Vue d'ensemble - Architecture Hexagonale

```
┌─────────────────────────────────────────────────────────────────┐
│                    ADAPTATEURS ENTRANTS                         │
│  ┌──────────────────┐              ┌──────────────────┐        │
│  │  REST Controller │              │  Spring Batch    │        │
│  │  (Spring Web)    │              │  Job Launcher    │        │
│  └────────┬─────────┘              └────────┬─────────┘        │
│           │                                  │                   │
│           ▼                                  ▼                   │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │           PORTS ENTRANTS (Interfaces)                   │   │
│  │  • FoodQueryService                                     │   │
│  │  • RecipeCalculatorService                              │   │
│  │  • DataIngestionPort                                    │   │
│  └───────────────────┬─────────────────────────────────────┘   │
└────────────────────────┼─────────────────────────────────────────┘
                         │
        ╔════════════════╧════════════════╗
        ║      DOMAINE MÉTIER (CORE)      ║
        ║                                  ║
        ║  • Food (Entity)                 ║
        ║  • Nutrient (Value Object)       ║
        ║  • Recipe (Aggregate)            ║
        ║  • ConflictDetector (Service)    ║
        ║  • NutritionalCalculator         ║
        ║  • Business Rules (validations)  ║
        ╚════════════════╤════════════════╝
                         │
┌────────────────────────┼─────────────────────────────────────────┐
│  ┌───────────────────┴─────────────────────────────────────┐   │
│  │           PORTS SORTANTS (Interfaces)                   │   │
│  │  • FoodRepository                                       │   │
│  │  • NutrientRepository                                   │   │
│  │  • DataSourceAdapter                                    │   │
│  │  • ConflictRepository                                   │   │
│  └───────────────────┬─────────────────────────────────────┘   │
│           │                                  │                   │
│           ▼                                  ▼                   │
│  ┌──────────────────┐              ┌──────────────────┐        │
│  │  PostgreSQL      │              │  HTTP Adapters   │        │
│  │  Repository      │              │  (USDA, CIQUAL,  │        │
│  │  (Spring Data)   │              │   CNF, etc.)     │        │
│  └──────────────────┘              └──────────────────┘        │
│                    ADAPTATEURS SORTANTS                         │
└─────────────────────────────────────────────────────────────────┘
```

---

## 📦 Structure des Packages (Architecture Hexagonale)

```
com.healthapp/
├── domain/                          # 🎯 CŒUR MÉTIER (pas de dépendances externes)
│   ├── model/                       # Entités et Value Objects
│   │   ├── Food.java
│   │   ├── Nutrient.java
│   │   ├── Recipe.java
│   │   ├── Phytochemical.java
│   │   └── Conflict.java
│   ├── service/                     # Services métier purs
│   │   ├── ConflictDetector.java
│   │   ├── NutritionalCalculator.java
│   │   └── DataValidator.java
│   └── port/                        # Interfaces (contrats)
│       ├── inbound/                 # ⬅️ Ports entrants
│       │   ├── FoodQueryUseCase.java
│       │   ├── RecipeCalculatorUseCase.java
│       │   ├── DataIngestionUseCase.java
│       │   └── ConflictManagementUseCase.java
│       └── outbound/                # ➡️ Ports sortants
│           ├── FoodRepository.java
│           ├── NutrientRepository.java
│           ├── DataSourceAdapter.java
│           └── ConflictRepository.java
│
├── adapter/                         # 🔌 ADAPTATEURS (implémentations)
│   ├── inbound/                     # Adaptateurs entrants
│   │   ├── rest/                    # REST API
│   │   │   ├── FoodController.java
│   │   │   ├── RecipeController.java
│   │   │   └── ConflictController.java
│   │   └── batch/                   # Spring Batch ETL
│   │       ├── CiqualIngestionJob.java
│   │       ├── UsdaIngestionJob.java
│   │       └── BatchJobLauncher.java
│   └── outbound/                    # Adaptateurs sortants
│       ├── persistence/             # Base de données
│       │   ├── JpaFoodRepository.java
│       │   ├── JpaNutrientRepository.java
│       │   └── entity/              # Entités JPA (mappers)
│       └── datasource/              # Sources externes
│           ├── CiqualHttpAdapter.java
│           ├── UsdaHttpAdapter.java
│           ├── CnfHttpAdapter.java
│           └── PfafHttpAdapter.java
│
└── config/                          # Configuration Spring
    ├── SecurityConfig.java
    ├── DataSourceConfig.java
    └── BatchConfig.java
```

---

## 🎯 Principe 1 : Domaine Métier Isolé

**Le cœur métier (`domain/`) ne doit JAMAIS dépendre de :**
- ❌ Spring Framework (`@Service`, `@Autowired`, etc.)
- ❌ JPA/Hibernate (`@Entity`, `@Table`, etc.)
- ❌ HTTP clients (RestTemplate, WebClient, etc.)
- ❌ JSON libraries (Jackson, Gson, etc.)

**Le domaine métier contient uniquement :**
- ✅ Entités métier (Food, Nutrient, Recipe)
- ✅ Value Objects (NutritionalValue, ConflictScore)
- ✅ Services métier purs (ConflictDetector, NutritionalCalculator)
- ✅ Interfaces de ports (FoodRepository, DataSourceAdapter)
- ✅ Règles métier et validations

---

## ⬅️ Ports Entrants (Use Cases)

### 1. FoodQueryUseCase
**Responsabilité** : Rechercher et récupérer des aliments
```java
public interface FoodQueryUseCase {
    List<Food> searchFoods(String query, FoodFilter filter);
    Optional<Food> getFoodById(Long id);
    List<Food> compareFoods(List<Long> foodIds);
}
```

### 2. RecipeCalculatorUseCase
**Responsabilité** : Calculer les valeurs nutritionnelles d'une recette
```java
public interface RecipeCalculatorUseCase {
    NutritionalProfile calculateRecipe(Recipe recipe);
    ConflictReport detectConflicts(Recipe recipe);
}
```

### 3. DataIngestionUseCase
**Responsabilité** : Orchestrer l'ingestion de données depuis les sources
```java
public interface DataIngestionUseCase {
    IngestionResult ingestFromSource(DataSource source);
    List<Conflict> detectConflicts(List<Food> foods);
}
```

---

## ➡️ Ports Sortants (Interfaces requises)

### 1. FoodRepository
**Responsabilité** : Persistence des aliments
```java
public interface FoodRepository {
    Food save(Food food);
    Optional<Food> findById(Long id);
    List<Food> findBySource(String source, Pageable pageable);
}
```

### 2. DataSourceAdapter
**Responsabilité** : Récupérer les données depuis les sources externes
```java
public interface DataSourceAdapter {
    List<Food> extractFoods(DataSource source);
    boolean isAvailable(DataSource source);
}
```

---

## 🔌 Adaptateurs - Implémentations Concrètes

### Adaptateurs Entrants

#### 1. REST API (Spring Web)
**Fichier** : `FoodController.java`
**Rôle** : Expose les endpoints HTTP, convertit JSON ↔ Domain
**Dépendances** : Spring Web, Jackson, Bean Validation

```java
@RestController
@RequestMapping("/api/v1/foods")
public class FoodController {
    private final FoodQueryUseCase foodQueryUseCase;

    @GetMapping
    public ResponseEntity<List<FoodDTO>> searchFoods(
        @RequestParam String query) {
        List<Food> foods = foodQueryUseCase.searchFoods(query, ...);
        return ResponseEntity.ok(FoodMapper.toDTOs(foods));
    }
}
```

#### 2. Spring Batch ETL
**Fichier** : `CiqualIngestionJob.java`
**Rôle** : Orchestration des jobs d'extraction mensuels
**Dépendances** : Spring Batch, Scheduling

```java
@Configuration
public class CiqualIngestionJob {
    private final DataIngestionUseCase ingestionUseCase;

    @Scheduled(cron = "0 0 2 1 * ?") // 1er du mois à 2h
    public void runMonthlyIngestion() {
        ingestionUseCase.ingestFromSource(DataSource.CIQUAL);
    }
}
```

### Adaptateurs Sortants

#### 1. PostgreSQL Repository (Spring Data JPA)
**Fichier** : `JpaFoodRepository.java`
**Rôle** : Implémente `FoodRepository` (port sortant) avec JPA
**Dépendances** : Spring Data JPA, Hibernate

```java
@Repository
public class JpaFoodRepository implements FoodRepository {
    private final SpringDataFoodRepository jpaRepo;

    @Override
    public Food save(Food domainFood) {
        FoodEntity entity = FoodEntityMapper.toEntity(domainFood);
        FoodEntity saved = jpaRepo.save(entity);
        return FoodEntityMapper.toDomain(saved);
    }
}
```

#### 2. HTTP Data Source Adapter
**Fichier** : `CiqualHttpAdapter.java`
**Rôle** : Implémente `DataSourceAdapter` pour Ciqual-ANSES
**Dépendances** : RestTemplate, Jackson

```java
@Component
public class CiqualHttpAdapter implements DataSourceAdapter {
    private final RestTemplate restTemplate;

    @Override
    public List<Food> extractFoods(DataSource source) {
        CiqualResponse response = restTemplate.getForObject(
            "https://ciqual.anses.fr/api/foods",
            CiqualResponse.class
        );
        return CiqualMapper.toDomainFoods(response);
    }
}
```

---

## 🔄 Flux de Données (Exemple Complet)

### Scénario : Recherche d'aliments via API REST

```
1. [CLIENT] → HTTP GET /api/v1/foods?query=pomme

2. [FoodController] (Adaptateur entrant REST)
   ↓ Appelle FoodQueryUseCase.searchFoods("pomme")

3. [FoodQueryService] (Implémentation du port entrant - Domaine)
   ↓ Applique règles métier (filtrage, validation)
   ↓ Appelle FoodRepository.findByName("pomme")

4. [JpaFoodRepository] (Adaptateur sortant PostgreSQL)
   ↓ Exécute requête SQL via Spring Data JPA
   ↓ Convertit FoodEntity → Food (domaine)

5. [FoodQueryService] (Domaine)
   ↓ Retourne List<Food> au contrôleur

6. [FoodController] (Adaptateur entrant REST)
   ↓ Convertit Food → FoodDTO (JSON)
   ↓ Retourne HTTP 200 avec JSON

7. [CLIENT] ← Reçoit la réponse JSON
```

---

## 🧪 Testabilité (Avantage clé de l'architecture hexagonale)

### Tests Unitaires du Domaine (sans mocks lourds)

```java
@Test
void shouldDetectConflictWhenVarianceAbove10Percent() {
    // Arrange - Domaine pur, pas de Spring
    ConflictDetector detector = new ConflictDetector();
    List<NutritionalValue> values = List.of(
        new NutritionalValue("USDA", 100.0),
        new NutritionalValue("CIQUAL", 115.0) // 15% variance
    );

    // Act
    Optional<Conflict> conflict = detector.detectConflict(values);

    // Assert
    assertTrue(conflict.isPresent());
    assertEquals(15.0, conflict.get().getVariancePercent());
}
```

### Tests d'Intégration des Adaptateurs

```java
@SpringBootTest
@Testcontainers
class JpaFoodRepositoryIntegrationTest {
    @Autowired
    private FoodRepository foodRepository; // Port (interface)

    @Test
    void shouldPersistFoodWithJsonbMetadata() {
        Food domainFood = new Food("Apple", "USDA", ...);
        Food saved = foodRepository.save(domainFood);
        assertNotNull(saved.getId());
    }
}
```

---

## 📊 Schéma Base de Données (Inchangé)

Les tables restent identiques mais sont maintenant **isolées dans la couche adaptateur** :

- `foods` : id, name, source, extraction_date, metadata (JSONB)
- `nutrients` : id, name, unit
- `food_nutrients` : food_id, nutrient_id, value, source, confidence
- `phytochemicals` : id, name, class
- `food_phytochemicals` : food_id, phytochemical_id, value, source
- `conflicts` : id, food_id, nutrient_id, sources, values, status, explanation
- `extraction_jobs` : id, source, status, start_time, end_time, error_log, version

**Note** : Les entités JPA (`@Entity`) vivent dans `adapter/outbound/persistence/entity/` et sont **différentes** des entités métier dans `domain/model/`. Un mapper fait la conversion.

---

## 🚀 Endpoints API Principaux (MVP)

Les endpoints restent identiques mais sont maintenant implémentés par des **adaptateurs REST** :

- `GET /api/v1/foods` : recherche aliments → `FoodController` → `FoodQueryUseCase`
- `POST /api/v1/foods/compare` : comparaison → `FoodController` → `FoodQueryUseCase`
- `POST /api/v1/recipes/calculate` : calcul recettes → `RecipeController` → `RecipeCalculatorUseCase`
- `GET /api/v1/conflicts` : conflits → `ConflictController` → `ConflictManagementUseCase`
- `GET /api/v1/phytochemicals` : phytochimiques → `PhytochemicalController` → `PhytochemicalQueryUseCase`

---

## 🔍 Monitoring & Suivi

**Implémenté via un adaptateur** : `MonitoringAdapter`

- Spring Boot Actuator (adaptateur pour métriques)
- UptimeRobot (surveillance externe)
- Dashboards Grafana/Kibana (visualisation logs)
- Alertes Slack/email (notifications)

**Principe** : Le domaine métier peut émettre des événements (`ConflictDetectedEvent`), mais ne dépend pas de Slack/Actuator. Un adaptateur écoute ces événements et les envoie aux systèmes de monitoring.

---

## ✅ Règles d'Architecture à Respecter

### 🔴 Dépendances Strictes (Règle de Dépendance)

```
Adaptateurs → Ports → Domaine
    ↑                    ↓
    └────────────────────┘
    (Injection de dépendance)
```

- **Domaine** : Ne dépend de RIEN (zéro import Spring/JPA/HTTP)
- **Ports** : Interfaces pures définies par le domaine
- **Adaptateurs** : Dépendent des ports et implémentent les interfaces

### 🟢 Validation de l'Architecture

**Outils recommandés** :
- ArchUnit : Tests automatisés de règles d'architecture
- JDepend : Analyse des dépendances de packages

```java
@Test
void domainShouldNotDependOnSpring() {
    noClasses()
        .that().resideInAPackage("..domain..")
        .should().dependOnClassesThat()
        .resideInAnyPackage("org.springframework..")
        .check(importedClasses);
}
```

---

## 📈 Migration Progressive (Story 1.1 → Hexagone)

**État actuel (Story 1.1)** :
- ✅ Entités JPA mélangées avec domaine (`Food.java` avec `@Entity`)
- ✅ Repositories Spring Data exposés directement

**Migration vers Hexagone** :
1. Créer `domain/model/Food.java` (POJO pur, sans annotations)
2. Renommer `Food.java` actuel en `FoodEntity.java` (dans `adapter/persistence/`)
3. Créer `FoodEntityMapper` pour convertir Entity ↔ Domain
4. Créer interface `FoodRepository` dans `domain/port/outbound/`
5. Implémenter `JpaFoodRepository` dans `adapter/outbound/persistence/`

**Cette migration peut être progressive** - un module à la fois.

---

## 🎓 Principes Hexagonaux Appliqués

1. **Indépendance du domaine** : Le cœur métier ne dépend d'aucun framework
2. **Ports comme contrats** : Les interfaces définissent les frontières
3. **Adaptateurs remplaçables** : Changer de BDD ou de source HTTP sans toucher au domaine
4. **Testabilité** : Tester le domaine sans Spring/BDD/HTTP
5. **Évolutivité** : Ajouter de nouveaux adaptateurs (GraphQL, gRPC) sans modifier le domaine

---

**Artefact architecture hexagonale pour healthapp – Version révisée par Winston 🏗️**
