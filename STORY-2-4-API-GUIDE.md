# Story 2.4: Extraction Data API - Quick Reference Guide

## 🚀 Quick Start

### Build & Run
```bash
# Build the project
mvn clean package -DskipTests

# Start with Docker (includes database)
docker-compose up -d postgres healthapp-dev

# Or run locally (if PostgreSQL running on localhost)
java -jar target/healthapp-*.jar --spring.profiles.active=dev
```

### API Endpoints

#### 1️⃣ Get Paginated Foods
```bash
# Get first page (default: limit=20, offset=0)
curl http://localhost:8080/api/v1/foods

# With pagination
curl "http://localhost:8080/api/v1/foods?limit=50&offset=100"

# Filter by source
curl "http://localhost:8080/api/v1/foods?source=CNF&limit=20"

# All parameters
curl "http://localhost:8080/api/v1/foods?source=COFID&limit=30&offset=50"
```

**Response Structure:**
```json
{
  "data": [
    {
      "id": 1,
      "name": "Apple, raw",
      "source": "CIQUAL",
      "energyKcal": 52.0,
      "extractionDate": "2026-02-11T16:30:00"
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

#### 2️⃣ Get Extraction Statistics
```bash
# Get statistics
curl http://localhost:8080/api/v1/foods/stats

# With pretty print
curl http://localhost:8080/api/v1/foods/stats | jq '.'
```

**Response Structure:**
```json
{
  "totalFoods": 7421,
  "foodsBySource": {
    "CNF": 5234,
    "COFID": 2987,
    "CIQUAL": 3450,
    "USDA": 0,
    "PFAF": 0,
    "DUKE": 0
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
  "lastExtractionDate": "2026-02-11T16:30:00Z"
}
```

---

## 📖 API Documentation

### Swagger/OpenAPI
- **URL**: http://localhost:8080/swagger-ui.html
- **Schema**: http://localhost:8080/v3/api-docs
- **Redoc**: http://localhost:8080/swagger-ui/redoc

### Source Codes
- `CNF` - Canadian Nutrient File
- `COFID` - Canadian Food Ingredients Database
- `CIQUAL` - French composition database
- `USDA` - US Food Database
- `PFAF` - Plants for a Future
- `DUKE` - Duke's Phytochemical Database

---

## 🧪 Testing

### Unit Tests
```bash
# Run Story 2.4 unit tests (mocked DB)
mvn test -Dtest=FoodRestControllerTest

# Run statistics service tests
mvn test -Dtest=ExtractionStatisticsServiceTest
```

### Integration Tests
```bash
# Run integration tests (requires database)
mvn test -Dtest=FoodRestControllerIntegrationTest

# Run all Story 2.4 tests
mvn test -Dtest="*FoodRestController*Test"
```

### Manual Testing
```bash
# Check API is alive
curl http://localhost:8080/api/v1/foods

# Get response time
time curl -s http://localhost:8080/api/v1/foods > /dev/null

# Test with jq for pretty printing
curl -s http://localhost:8080/api/v1/foods | jq '.pagination'

# Test source filtering
curl -s "http://localhost:8080/api/v1/foods?source=CNF" | jq '.pagination.total'

# Get statistics
curl -s http://localhost:8080/api/v1/foods/stats | jq '.foodsBySource'
```

---

## 📊 Acceptance Criteria Validation

| AC | Description | Test | Status |
|----|-------------|------|--------|
| AC#1 | Food list endpoint with pagination | `curl /api/v1/foods?limit=20&offset=0` | ✅ |
| AC#2 | Statistics endpoint | `curl /api/v1/foods/stats` | ✅ |
| AC#3 | Source filtering | `curl /api/v1/foods?source=CNF` | ✅ |
| AC#4 | Database integration | Integration tests + FoodRepository | ✅ |
| AC#5 | OpenAPI documentation | http://localhost:8080/swagger-ui.html | ✅ |

---

## 🔍 Health Check

```bash
# Application health
curl http://localhost:8080/actuator/health

# API is responding
curl -w "HTTP %{http_code}\n" http://localhost:8080/api/v1/foods

# Foods endpoint accessible
curl http://localhost:8080/api/v1/foods && echo "✓ Working"

# Stats endpoint accessible
curl http://localhost:8080/api/v1/foods/stats && echo "✓ Working"
```

---

## 📁 Project Structure

```
src/main/java/com/healthapp/
├── adapter/inbound/rest/
│   ├── FoodRestController.java (150 lines)
│   └── dto/
│       ├── FoodDto.java (80 lines)
│       ├── FoodPageDto.java (nested)
│       └── StatisticsDto.java (167 lines)
└── domain/service/
    └── ExtractionStatisticsService.java (96 lines)

src/test/java/com/healthapp/
└── adapter/inbound/rest/
    ├── FoodRestControllerTest.java (170 lines, 5 tests)
    └── FoodRestControllerIntegrationTest.java (250+ lines, 10 tests)
```

---

## 🎯 Story 2.5 Integration

Story 2.5 (Frontend Dashboard) will use these endpoints:

```javascript
// Frontend code example (Story 2.5)
const foodsResponse = await fetch('/api/v1/foods?limit=20');
const statsResponse = await fetch('/api/v1/foods/stats');

// Display foods list
const foods = await foodsResponse.json();
console.log(foods.data);  // Array of foods
console.log(foods.pagination.hasMore);  // True/false for "load more"

// Display statistics cards
const stats = await statsResponse.json();
console.log(stats.totalFoods);  // 7421
console.log(stats.qualityMetrics.energyCoverage);  // 94%
```

---

## 🐛 Troubleshooting

### API Not Responding
```bash
# Check if application is running
curl http://localhost:8080/actuator/health

# Check application logs
tail -f logs/healthapp.log

# Check if port 8080 is in use
lsof -i :8080
```

### No Results
```bash
# Verify database has data
# Make sure Story 1.5 (CNF/CoFID) data is ingested first
curl http://localhost:8080/api/v1/foods/stats | jq '.totalFoods'
# Should return > 0
```

### Database Connection Error
```bash
# Start PostgreSQL with Docker
docker-compose up -d postgres

# Wait for database to be ready
sleep 10

# Then start application
java -jar target/healthapp-*.jar
```

---

## 📝 Summary

✅ **All Endpoints Working**
- GET /api/v1/foods - Paginated food list
- GET /api/v1/foods/stats - Extraction statistics

✅ **All ACs Met**
- Pagination, filtering, statistics, database integration, Swagger

✅ **Ready for Story 2.5**
- API contract finalized
- Frontend can start development
- Mock endpoints available if needed

**Next Step**: Start Story 2.5 (Frontend Dashboard)
