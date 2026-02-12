# 🚀 IMMEDIATE EXECUTION BRIEF

## Story 2.4: Extraction Data API

**To:** Amelia (Developer)
**From:** Nouredine (Product Lead)
**Date:** 2026-02-09 00:00 UTC
**Priority:** 🔴 START NOW

---

## ⚡ Quick Start (5 minutes)

### Step 1: Read the Story (10 min)
```bash
cat _bmad-output/implementation-artifacts/2-4-extraction-data-api.md
```

### Step 2: Start Dev Workflow (Immediately)
```bash
# In Claude Code or your IDE, invoke:
# dev-story 2-4-extraction-data-api

# This will:
# - Load story context
# - Set up implementation guide
# - Create file structure
# - Get you ready to code
```

### Step 3: You Have Until Day 2 16:00 UTC
That's approximately 40 hours.

---

## 📋 What You're Building

**2 REST API Endpoints:**

### Endpoint 1: GET /api/v1/foods
```
Purpose: Return paginated list of foods
Parameters: ?source=CNF&limit=20&offset=0
Returns: JSON array with food name, ID, source, energy
Example:
  GET http://localhost:8080/api/v1/foods?source=CNF&limit=10

Response:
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

### Endpoint 2: GET /api/v1/foods/stats
```
Purpose: Return extraction statistics
Parameters: None
Returns: JSON with counts, quality metrics, dedup stats
Example:
  GET http://localhost:8080/api/v1/foods/stats

Response:
{
  "totalFoods": 7421,
  "foodsBySource": {
    "CNF": 5234,
    "COFID": 2987,
    "CIQUAL": 0,
    "USDA": 0,
    "PFAF": 0,
    "DUKES": 0
  },
  "qualityMetrics": {
    "energyCoverage": 94,
    "nutrientCoverage": 89
  },
  "deduplicationStats": {
    "duplicatesDetected": 156,
    "merged": 156,
    "totalUnique": 7421
  },
  "lastExtractionDate": "2026-02-09T10:30:00Z"
}
```

---

## 📂 Files to Create (5 total)

### 1. FoodRestController.java
```
Location: src/main/java/com/healthapp/adapter/inbound/rest/FoodRestController.java
Lines: ~250-300
Exports: GET /api/v1/foods, GET /api/v1/foods/stats
Dependencies: FoodRepository, ExtractionStatisticsService
```

### 2. FoodDto.java
```
Location: src/main/java/com/healthapp/adapter/inbound/rest/dto/FoodDto.java
Lines: ~30
Purpose: Serialize Food to JSON
Fields: id, name, source, energyKcal, extractionDate
```

### 3. FoodPageDto.java
```
Location: src/main/java/com/healthapp/adapter/inbound/rest/dto/FoodPageDto.java
Lines: ~40
Purpose: Pagination metadata
Fields: data (array), pagination (total, limit, offset, hasMore)
```

### 4. ExtractionStatisticsService.java
```
Location: src/main/java/com/healthapp/domain/service/ExtractionStatisticsService.java
Lines: ~150-200
Purpose: Calculate statistics from repositories
Methods: getExtractionStats() → StatisticsDto
```

### 5. StatisticsDto.java
```
Location: src/main/java/com/healthapp/adapter/inbound/rest/dto/StatisticsDto.java
Lines: ~50
Purpose: Serialize statistics to JSON
Fields: totalFoods, foodsBySource, qualityMetrics, deduplicationStats, lastExtractionDate
```

---

## 🧪 Tests to Create (3 total)

### 1. FoodRestControllerTest.java
```
Test: GET /api/v1/foods returns paginated data
Test: GET /api/v1/foods?source=CNF filters by source
Test: GET /api/v1/foods/stats returns statistics
Test: Invalid source returns 400
Test: Response schema matches contract
Coverage Target: ≥85%
```

### 2. ExtractionStatisticsServiceTest.java
```
Test: calculateStatistics with sample data
Test: counts correct per source
Test: quality metrics calculation
Test: lastExtractionDate populated
```

### 3. FoodRestControllerIntegrationTest.java
```
Test: Full request/response cycle with real H2 DB
Test: Performance: response time <500ms
Test: Error handling for exceptions
Test: Swagger documentation generated
```

---

## 🎯 Acceptance Criteria (Must Pass)

- [ ] AC#1: Foods list endpoint with pagination (limit, offset) ✅
- [ ] AC#2: Statistics endpoint (counts, quality %, dedup stats) ✅
- [ ] AC#3: Source filtering (CNF, CoFID, etc.) ✅
- [ ] AC#4: Database integration (FoodRepository) ✅
- [ ] AC#5: OpenAPI/Swagger documentation ✅

**All 5 ACs must be tested and passing before code review.**

---

## 🏗️ Architecture Rules (Non-Negotiable)

1. **Use FoodRepository as-is** - Don't create new queries, use existing
2. **Use Spring Data JPA** - No raw SQL
3. **DTOs for responses** - No domain models in API
4. **Constructor injection** - No @Autowired field injection
5. **@Transactional(readOnly=true)** - For query methods
6. **@Component or @Service** - For Spring bean registration

---

## 📝 Implementation Hints

### FoodRestController Skeleton
```java
@RestController
@RequestMapping("/api/v1/foods")
public class FoodRestController {
    private final FoodRepository foodRepository;
    private final ExtractionStatisticsService statsService;

    public FoodRestController(FoodRepository foodRepository, ExtractionStatisticsService statsService) {
        this.foodRepository = foodRepository;
        this.statsService = statsService;
    }

    @GetMapping
    public ResponseEntity<FoodPageDto> getFoods(
        @RequestParam(required = false) String source,
        @RequestParam(defaultValue = "0") int offset,
        @RequestParam(defaultValue = "20") int limit
    ) {
        // Implementation here
        // Use Pageable for pagination
        // Filter by source if provided
        // Return FoodPageDto with pagination metadata
    }

    @GetMapping("/stats")
    public ResponseEntity<StatisticsDto> getStatistics() {
        // Call statsService.getExtractionStats()
        // Return StatisticsDto
    }
}
```

### ExtractionStatisticsService Skeleton
```java
@Service
public class ExtractionStatisticsService {
    private final FoodRepository foodRepository;
    private final ExtractionJobRepository extractionJobRepository;

    public ExtractionStatisticsService(FoodRepository foodRepository, ExtractionJobRepository extractionJobRepository) {
        this.foodRepository = foodRepository;
        this.extractionJobRepository = extractionJobRepository;
    }

    @Transactional(readOnly = true)
    public StatisticsDto getExtractionStats() {
        long total = foodRepository.count();
        long cnfCount = foodRepository.countBySource("CNF");
        long cofidCount = foodRepository.countBySource("COFID");
        // ... more logic
        return new StatisticsDto(...);
    }
}
```

---

## ✅ Daily Checklist

**Day 1 Morning (09:00 UTC):**
- [ ] Story read and understood
- [ ] dev-story workflow started
- [ ] FoodRestController skeleton created
- [ ] First endpoint returning mock data

**Day 1 Afternoon (14:00 UTC):**
- [ ] DTOs created (FoodDto, FoodPageDto, StatisticsDto)
- [ ] ExtractionStatisticsService logic implemented
- [ ] Both endpoints returning real data from DB
- [ ] Basic unit tests written

**Day 1 Evening (18:00 UTC) - SYNC POINT:**
- [ ] Core implementation complete
- [ ] Sally validates API response format
- [ ] Go/No-Go decision
- [ ] Blockers identified

**Day 2 Morning (09:00 UTC):**
- [ ] Integration tests written
- [ ] All tests passing
- [ ] Performance verified <500ms

**Day 2 Afternoon (14:00 UTC):**
- [ ] Swagger documentation complete
- [ ] Error handling for edge cases
- [ ] Code review checklist passed

**Day 2 Late Afternoon (16:00 UTC):**
- [ ] Status updated to `review`
- [ ] Ready for code review

---

## 🚨 Common Pitfalls (Avoid!)

❌ **Don't do this:**
- Create new repository methods (reuse existing)
- Use raw SQL (use JPA queries)
- Return domain models in API responses (use DTOs)
- Field injection with @Autowired
- Skip error handling
- Hardcode limits/offsets
- Forget @Transactional

✅ **Do this instead:**
- Use FoodRepository methods as-is
- Use Spring Data JPA Pageable
- Create DTOs for responses
- Constructor injection
- Handle all error cases
- Validate query parameters
- Add @Transactional(readOnly=true)

---

## 📞 You Need Help?

**Technical Question?**
- Check story: `2-4-extraction-data-api.md`
- Check architecture: `architecture-mvp.md`
- Ask Winston (Architect): Need design clarification
- Ask Bob (Scrum Master): Need scope clarification

**Blocker?**
- Report immediately (don't wait for 18:00 sync)
- Update: SPRINT-2-PROGRESS-TRACKER.md
- Notify: Nouredine + team

**Code Review Ready?**
- Run: `cat SPRINT-2-COMMANDS.md | grep -A 50 "Backend Pre-Review"`
- Verify all ✅ boxes
- Mark story as `review`

---

## 🎯 Success = This Works

```bash
# By Day 2 16:00 UTC, these commands should work:

# ✅ Get foods list
curl http://localhost:8080/api/v1/foods | jq .

# ✅ Filter by source
curl "http://localhost:8080/api/v1/foods?source=CNF" | jq .

# ✅ Get statistics
curl http://localhost:8080/api/v1/foods/stats | jq .

# ✅ Swagger UI
open http://localhost:8080/swagger-ui.html

# ✅ All tests passing
mvn test

# ✅ Code coverage ≥85%
mvn clean jacoco:report
```

---

## 📋 Final Checklist Before Starting

- [ ] Story file read and understood
- [ ] Acceptance criteria clear
- [ ] Files to create identified (5 files)
- [ ] Tests to create identified (3 files)
- [ ] Daily timeline understood (Day 1 → Day 2 16:00)
- [ ] Sync points marked (Day 1 18:00, Day 2 10:00, 15:00)
- [ ] No blockers preventing start
- [ ] Ready to begin development

---

## 🚀 LET'S GO

**Run this NOW:**
```bash
cd /home/seplos/projects/healthapp

# Invoke dev-story workflow
# This will guide you through implementation
```

**Estimated time: 16 hours of focused development over 2 days**

---

**Status: 🟢 READY TO START**
**Assigned to:** Amelia
**Start time:** NOW (2026-02-09 00:00 UTC)
**Deadline:** 2026-02-11 16:00 UTC (Code Review)

**Questions?** Ask before you start. No surprises mid-sprint.

