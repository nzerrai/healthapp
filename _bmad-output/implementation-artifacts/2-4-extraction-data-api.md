# Story 2.4: Extraction Data API

Status: ready-for-dev

## Quick Win: Data Visibility Sprint

This story is part of the **Data Visibility Quick Win** - a fast-tracked feature to expose extracted food data and quality metrics through REST APIs, enabling immediate business visibility.

**Associated Story:** 2.5 (Extraction Dashboard - UI frontend for this API)

---

## Story

As a **Backend Developer/Data Engineer**,
I want **a REST API that exposes extracted food data and extraction statistics**,
So that **stakeholders can see actual data in the system and validate extraction success**.

---

## Acceptance Criteria

### AC#1: Food List Endpoint

**Given** foods have been extracted and stored in the database
**When** GET /api/v1/foods is called with optional filters
**Then**
- Response includes paginated list of foods with name, ID, source, energyKcal
- Supports query parameters: ?source=CNF&limit=20&offset=0
- Returns HTTP 200 with JSON array
- Response time <500ms P95
- Pagination defaults: limit=20, offset=0, max=100

**Example Response:**
```json
{
  "data": [
    {
      "id": 1,
      "name": "Apple, raw",
      "source": "CIQUAL",
      "energyKcal": 52.0,
      "extractionDate": "2026-02-09"
    }
  ],
  "pagination": {
    "total": 7421,
    "limit": 20,
    "offset": 0,
    "hasMore": true
  }
}
```

### AC#2: Extraction Statistics Endpoint

**Given** data extraction has completed
**When** GET /api/v1/foods/stats is called
**Then**
- Returns aggregated extraction statistics:
  - `totalFoods`: Total count across all sources
  - `foodsBySource`: Count per source (CNF, CoFID, CIQUAL, USDA, PFAF, Duke's)
  - `qualityMetrics.energyCoverage`: % of foods with energy values
  - `qualityMetrics.nutrientCoverage`: % of foods with nutrient data
  - `deduplicationStats.duplicatesDetected`: Count of cross-source duplicates
  - `deduplicationStats.merged`: Count merged into single records
  - `lastExtractionDate`: ISO date of latest extraction

**Example Response:**
```json
{
  "totalFoods": 7421,
  "foodsBySource": {
    "CNF": 5234,
    "COFID": 2987,
    "CIQUAL": 3450,
    "USDA": 0,
    "PFAF": 0,
    "DUKES": 0
  },
  "qualityMetrics": {
    "energyCoverage": 94,
    "nutrientCoverage": 89,
    "proteinCoverage": 92,
    "vitaminACoverage": 78
  },
  "deduplicationStats": {
    "duplicatesDetected": 156,
    "merged": 156,
    "totalUnique": 7421
  },
  "lastExtractionDate": "2026-02-09T10:30:00Z"
}
```

### AC#3: Source Filtering

**Given** a user wants to see foods from specific sources
**When** GET /api/v1/foods?source=CNF is called
**Then**
- Results filtered to only specified source
- Multiple sources supported: ?source=CNF,COFID
- Invalid source values return HTTP 400 with error message
- Filtering is case-insensitive (cnf = CNF)

### AC#4: Database Integration

**Given** APIs are implemented
**When** requests are processed
**Then**
- Data comes directly from PostgreSQL foods + food_nutrients tables
- Queries use Spring Data JPA with pagination
- No duplicate queries or N+1 problems
- Transaction boundaries are appropriate (@Transactional)

### AC#5: Documentation

**Given** developers need to integrate this API
**When** they access the API
**Then**
- Swagger/OpenAPI documentation is auto-generated
- Each endpoint has clear parameter descriptions
- Response schemas are documented
- Error codes (400, 404, 500) are documented

---

## Tasks / Subtasks

### Task 1: REST Controller Implementation (AC#1, #3, #4)
- [ ] 1.1 Create FoodRestController in adapter/inbound/rest/
- [ ] 1.2 Implement GET /api/v1/foods endpoint with pagination
- [ ] 1.3 Implement source filtering logic
- [ ] 1.4 Add validation for query parameters (limit, offset)
- [ ] 1.5 Create FoodDto for response serialization
- [ ] 1.6 Add error handling for invalid sources
- [ ] 1.7 Create FoodPageDto for pagination metadata

### Task 2: Statistics Service (AC#2)
- [ ] 2.1 Create ExtractionStatisticsService in domain/service/
- [ ] 2.2 Implement method to calculate statistics from repositories
- [ ] 2.3 Count foods by source (6 sources: CNF, CoFID, CIQUAL, USDA, PFAF, Duke's)
- [ ] 2.4 Calculate quality metrics (% energy, nutrient coverage)
- [ ] 2.5 Get deduplication statistics from DeduplicationItemProcessor cache or DB
- [ ] 2.6 Get last extraction date from extraction_jobs table
- [ ] 2.7 Create StatisticsDto for response serialization

### Task 3: Statistics Endpoint (AC#2)
- [ ] 3.1 Add GET /api/v1/foods/stats endpoint to FoodRestController
- [ ] 3.2 Inject ExtractionStatisticsService
- [ ] 3.3 Call service and return statistics
- [ ] 3.4 Add error handling if service fails

### Task 4: Testing (AC#1-5)
- [ ] 4.1 Create FoodRestControllerTest (unit tests with MockMvc)
  - [ ] 4.1a Test GET /foods returns 200 with paginated data
  - [ ] 4.1b Test limit and offset parameters
  - [ ] 4.1c Test source filtering
  - [ ] 4.1d Test invalid source returns 400
  - [ ] 4.1e Test response structure matches schema
- [ ] 4.2 Create ExtractionStatisticsServiceTest (unit tests)
  - [ ] 4.2a Test statistics calculation with sample data
  - [ ] 4.2b Test counts are correct per source
  - [ ] 4.2c Test quality metrics calculation
- [ ] 4.3 Create FoodRestControllerIntegrationTest
  - [ ] 4.3a Test with real H2 in-memory database
  - [ ] 4.3b Test full request/response cycle
  - [ ] 4.3c Test performance: response time <500ms
- [ ] 4.4 Test coverage ≥85%

### Task 5: OpenAPI Documentation (AC#5)
- [ ] 5.1 Add Springdoc-OpenAPI dependency (if not present)
- [ ] 5.2 Add @Operation/@ApiResponse annotations to controllers
- [ ] 5.3 Document FoodDto and StatisticsDto with @Schema
- [ ] 5.4 Add examples to each endpoint
- [ ] 5.5 Verify Swagger UI at /swagger-ui.html shows correct endpoints

---

## Dev Notes

### Architecture & Patterns

- **Layer:** Adapter (Inbound REST) + Domain Service
- **Pattern:** REST Controller + Spring Data JPA repositories
- **Dependency Injection:** Constructor injection, Spring @Component/@Service
- **Database:** PostgreSQL with existing FoodRepository interface
- **Transaction:** Use @Transactional(readOnly=true) for queries

### Source Code Structure

**Primary Files to Create:**
- `src/main/java/com/healthapp/adapter/inbound/rest/FoodRestController.java` (250-300 lines)
- `src/main/java/com/healthapp/adapter/inbound/rest/dto/FoodDto.java` (record or class, ~30 lines)
- `src/main/java/com/healthapp/adapter/inbound/rest/dto/FoodPageDto.java` (~40 lines)
- `src/main/java/com/healthapp/domain/service/ExtractionStatisticsService.java` (150-200 lines)
- `src/main/java/com/healthapp/adapter/inbound/rest/dto/StatisticsDto.java` (record, ~50 lines)

**Files to Modify:**
- `pom.xml` - Ensure springdoc-openapi dependency (version 2.x for Spring Boot 3)
- Spring Boot application.properties - Add Swagger UI endpoint if needed

**Existing Resources to Integrate:**
- FoodRepository (existing interface in persistence layer)
- Food domain model (existing)
- extraction_jobs table (existing)

### Testing Standards

- **Unit Tests:** MockMvc for controllers, mock repositories for services
- **Integration Tests:** TestContainers with PostgreSQL or H2 in-memory
- **Performance Tests:** Measure response time with 1000+ foods in DB
- **Coverage:** Aim for ≥85% (aim for all ACs covered)

### Key Implementation Details

**Pagination:**
- Use Spring Data's Pageable interface
- Controller converts it to custom PaginationDto
- Query: `Page<Food> foods = foodRepository.findAll(pageable);`

**Source Filtering:**
- Store 6 source constants (enum or constants class)
- Use JPA @Query with WHERE clause: `WHERE food.source IN (?1)`
- Handle CSV format: split "CNF,COFID" into List

**Quality Metrics:**
- Count foods where energyKcal IS NOT NULL / total * 100
- Count foods where nutrients.size() > 0 / total * 100
- Query: `SELECT COUNT(*) WHERE energyKcal IS NOT NULL`

**Statistics Cache (Optional):**
- Consider caching /stats endpoint (changes only after extraction job)
- Use @Cacheable("foodStats") with TTL=1 hour
- Clear cache after extraction job completes

### Potential Risks & Mitigations

| Risk | Mitigation |
|------|-----------|
| Large dataset returns slow | Enforce max limit=100, use database indexing on source field |
| N+1 query on food_nutrients | Use @Query with JOIN FETCH or lazy load with open session filter |
| Clients overwhelm with requests | Add basic rate limiting (optional, later) |
| Statistics accuracy | Statistics calculated fresh each call (no staleness) |
| Missing source constant | Validation fails early with clear 400 error |

---

## Dev Context & Guardrails

### Critical Implementation Rules

1. **Never modify FoodRepository interface** - Use it as-is, add new queries if needed
2. **Always use pagination** - Never return all foods in one query
3. **Source values are case-insensitive** - Normalize to uppercase before comparison
4. **Response schema must match examples** - Use exact field names and types
5. **All endpoints must be under /api/v1/** - Consistency with future API versioning

### Architecture Compliance

**Per architecture-mvp.md:**
- REST endpoints follow Spring REST conventions
- DTOs for request/response serialization (no domain models in API)
- Service layer for business logic (statistics calculation)
- Repositories injected via constructor
- Transaction boundaries at service/repository level

### Project Structure Notes

**Verified Structure:**
```
src/main/java/com/healthapp/
├── adapter/
│   ├── inbound/
│   │   ├── rest/          ← FoodRestController goes here (NEW)
│   │   │   ├── FoodRestController.java (NEW)
│   │   │   └── dto/       ← DTOs go here (NEW)
│   │   │       ├── FoodDto.java (NEW)
│   │   │       ├── FoodPageDto.java (NEW)
│   │   │       └── StatisticsDto.java (NEW)
│   ├── outbound/
│   │   ├── persistence/
│   │   │   └── repository/FoodRepository.java (EXISTING - use as-is)
├── domain/
│   ├── model/Food.java (EXISTING - for reference)
│   ├── service/
│   │   └── ExtractionStatisticsService.java (NEW)
```

---

## Context from Previous Stories

### Story 1.5 Intelligence (CNF & CoFID Adapters)

**Learnings:**
- DeduplicationItemProcessor maintains in-memory cache of processed foods
- Deduplication counts stored in AtomicInteger (`getDeduplicatedCount()`)
- Cache is reset via `resetStatistics()` - consider whether to preserve between runs
- FoodItemWriter has statistics: `foodsWritten`, `foodsFailed` counters
- Database persistence uses Spring Data JPA repositories

**Relevant Interfaces to Use:**
- `FoodRepository` - Query foods by source, count, pagination
- `DeduplicationItemProcessor` - May expose dedup stats (check if public method exists)
- `ExtractionJobRepository` - Get last extraction date from extraction_jobs table

**Implementation Pattern from 1.5:**
- Use `AtomicInteger` for thread-safe counters (if caching stats)
- Constructor injection of repositories
- `@Component` or `@Service` for Spring beans
- Transactional queries with `@Transactional(readOnly=true)`

---

## References

- [Architecture: REST Adapter Pattern](story-context: architecture-mvp.md#rest-endpoints)
- [Story 1.5: Food Models & Repositories](2-4-extraction-data-api.md → 1-5-cnf-cofid-adapters.md)
- [DB Schema: foods + extraction_jobs](story-context: epics.md#epic-1-story-11)
- [Spring Data JPA Pagination](https://docs.spring.io/spring-data/jpa/reference/repositories/query-methods-details.html#repositories.limit-query-results)
- [Springdoc OpenAPI](https://springdoc.org/v1.6.8/properties.html)

---

## Dev Agent Record

### Agent Model Used

Claude Haiku 4.5 (claude-haiku-4-5-20251001)

### Status

**Created:** 2026-02-09
**Epic:** 2 (Data Quality & Conflict Detection Engine - Extended)
**Type:** Quick Win - Data Visibility Sprint
**Ready for Implementation:** ✅ YES

### Completion Notes

None yet - Story just created.

### File List

**To Be Created (5 files):**
- FoodRestController.java
- FoodDto.java
- FoodPageDto.java
- ExtractionStatisticsService.java
- StatisticsDto.java

**To Be Modified (1 file):**
- pom.xml (if springdoc-openapi not present)

**To Be Created - Tests (3 files):**
- FoodRestControllerTest.java
- ExtractionStatisticsServiceTest.java
- FoodRestControllerIntegrationTest.java

**Total:** 8 files (5 main + 1 config + 2+ tests)

