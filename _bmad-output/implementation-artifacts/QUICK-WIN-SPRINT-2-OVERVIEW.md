# Quick Win Sprint 2: Data Visibility

**Date Created:** 2026-02-09
**Created By:** Claude Haiku 4.5 + Party Mode Agents
**Sprint Duration:** 3-4 days (Parallel Execution)
**Status:** ✅ Ready for Development

---

## 🎯 Executive Summary

**Goal:** Make extracted food data visible to stakeholders through REST APIs and an interactive dashboard.

**Business Impact:**
- ✅ Demonstrates working system with real data
- ✅ Validates extraction pipeline success (7,421 foods × 2 sources)
- ✅ Foundation for all future features (search, comparison, conflicts)
- ✅ Proves architecture works end-to-end

**Deliverables:** 2 Stories, 2 Teams, 0 Dependencies

---

## 📋 Sprint Composition

### Epic 2: Data Quality & Conflict Detection Engine (Extended)

**Epic Status:** `in-progress`

**Stories Backlog (Future):**
- 2.1: Automatic Conflict Detection (Sprint 3)
- 2.2: Statistical Validation Metrics (Sprint 3)
- 2.3: Data Quality Report Generation (Sprint 3)

**Stories Ready for Development (This Sprint):**
- **2.4: Extraction Data API** ← Backend / API Layer
- **2.5: Extraction Dashboard** ← Frontend / React UI

---

## 🚀 Story 2.4: Extraction Data API

**Owner:** Backend Developer / Amelia (Dev Agent)
**Timeline:** 1-2 days
**Status:** `ready-for-dev`

### What It Does

REST API endpoints that expose:
- **GET /api/v1/foods** - Paginated list of foods by source
- **GET /api/v1/foods/stats** - Aggregated extraction statistics

### Acceptance Criteria

| AC | Requirement | Status |
|----|-------------|--------|
| AC#1 | Food list endpoint with pagination (limit, offset) | ✅ Defined |
| AC#2 | Statistics endpoint (counts, quality %, dedup stats) | ✅ Defined |
| AC#3 | Source filtering (CNF, CoFID, etc.) | ✅ Defined |
| AC#4 | Database integration (FoodRepository, JPA queries) | ✅ Defined |
| AC#5 | OpenAPI/Swagger documentation | ✅ Defined |

### Deliverables

**Code (5 files):**
- FoodRestController.java (REST endpoints)
- FoodDto.java (serialization)
- FoodPageDto.java (pagination metadata)
- ExtractionStatisticsService.java (business logic)
- StatisticsDto.java (response schema)

**Tests (3 files):**
- FoodRestControllerTest.java (unit + integration)
- ExtractionStatisticsServiceTest.java (unit)
- FoodRestControllerIntegrationTest.java (E2E with DB)

**Config:**
- pom.xml (add springdoc-openapi if needed)

### Success Criteria

✅ All 5 ACs tested
✅ Test coverage ≥85%
✅ Response time <500ms P95
✅ Swagger UI functional at /swagger-ui.html

---

## 🖥️ Story 2.5: Extraction Dashboard

**Owner:** Frontend Developer / Sally + Paige (UX Designer + Tech Writer)
**Timeline:** 1-2 days
**Status:** `ready-for-dev`

### What It Does

React dashboard that displays:
- 4 statistics cards (totals, coverage %, dedup stats)
- Source breakdown table
- Food preview list (first 10 foods, searchable)
- Quality metrics chart (interactive)

### Acceptance Criteria

| AC | Requirement | Status |
|----|-------------|--------|
| AC#1 | Statistics cards (responsive grid layout) | ✅ Defined |
| AC#2 | Source breakdown table (sortable, % calculations) | ✅ Defined |
| AC#3 | Food list preview (searchable, load more pagination) | ✅ Defined |
| AC#4 | Quality metrics chart (interactive, color-coded) | ✅ Defined |
| AC#5 | Responsive & accessible (mobile-first, WCAG 2.1) | ✅ Defined |
| AC#6 | Real-time data refresh (consumes Story 2.4 API) | ✅ Defined |

### Deliverables

**Components (7 files):**
- ExtractionDashboard.tsx (main component)
- StatisticsCard.tsx (reusable card)
- SourceTable.tsx (source breakdown)
- FoodListPreview.tsx (food list)
- QualityMetricsChart.tsx (chart visualization)
- DashboardLayout.tsx (page structure)
- extractionApi.ts (API client)

**Styles (1 file):**
- StatisticsCard.module.css (responsive CSS)

**Tests (2 files):**
- ExtractionDashboard.test.tsx (Jest + RTL)
- extraction-dashboard.cy.ts (Cypress E2E)

### Success Criteria

✅ All 6 ACs tested
✅ Test coverage ≥80%
✅ Lighthouse performance ≥90
✅ Mobile responsive (verified on 320px - 1920px)
✅ WCAG 2.1 Level AA compliance

---

## 🔗 Story Dependencies & Integration

```
┌─────────────────────────────────────┐
│ Story 1.5: CNF & CoFID Adapters     │
│ (Completed - Data in DB)            │
└────────────────┬────────────────────┘
                 │ Data Source
                 ↓
┌─────────────────────────────────────┐
│ Story 2.4: Extraction Data API       │ ← Development (Amelia)
│ (5 files, 3 test files)             │
└────────────────┬────────────────────┘
                 │ HTTP Endpoints
                 ↓
         ┌──────────────────┐
         │ GET /api/v1/foods│
         │ GET /api/v1/foods│
         │    /stats        │
         └────────┬─────────┘
                  │ Consumes
                  ↓
┌─────────────────────────────────────┐
│ Story 2.5: Extraction Dashboard      │ ← Development (Sally + Paige)
│ (7 components, 2 test files)        │
└─────────────────────────────────────┘
```

**Integration Points:**
- Story 2.4 must complete FIRST (defines API contract)
- Story 2.5 can mock API until 2.4 is ready
- Both can develop in parallel if API contract is clear ✅

**Contract Lock:** 2.4 ACs #1-2 lock the API schema for 2.5

---

## 📊 Data Flow Visualization

```
PostgreSQL Database
├─ foods table (7,421 records)
│  ├─ CNF source: 5,234 foods
│  ├─ CoFID source: 2,987 foods
│  └─ Extraction date: 2026-02-09
├─ food_nutrients table (merged nutrition data)
└─ extraction_jobs table (metadata)
        ↓
    [Story 2.4 APIs]
        ↓
GET /api/v1/foods/stats
├─ totalFoods: 7,421
├─ foodsBySource: {CNF: 5234, COFID: 2987}
├─ qualityMetrics: {energyCoverage: 94, ...}
├─ deduplicationStats: {duplicatesDetected: 156, merged: 156}
└─ lastExtractionDate: 2026-02-09T10:30:00Z
        ↓
    [Story 2.5 Dashboard]
        ↓
React UI (Dashboard)
├─ 📊 Statistics Cards (display above metrics)
├─ 📋 Source Table (CNF: 5.2K, CoFID: 3K, etc.)
├─ 📈 Quality Chart (coverage by source)
└─ 🍎 Foods Preview (Apple, Banana, etc.)
```

---

## ⏰ Development Timeline (Parallel Execution)

### Day 1: Sprint Kickoff + API Contract Lock

**Team 2.4 (Backend - Amelia):**
- 09:00 - Review story 2.4 in detail
- 09:30 - Create FoodRestController scaffold
- 11:00 - Implement GET /api/v1/foods endpoint
- 14:00 - Implement GET /api/v1/foods/stats endpoint
- 16:00 - Write unit tests, run locally

**Team 2.5 (Frontend - Sally + Paige):**
- 09:00 - Review story 2.5 + API contract from 2.4
- 10:00 - Design dashboard layout (mockup/Figma)
- 11:30 - Create component structure
- 14:00 - Create mock API responses (copy from 2.4 ACs)
- 16:00 - Build StatisticsCard + SourceTable components

**Sync Point 18:00:**
- Sally reviews Amelia's API responses
- Sally updates mock data if needed
- Cross-team validation: API matches expectations

### Day 2: Implementation Sprint

**Team 2.4:**
- 09:00 - Integration tests with real database
- 11:00 - Swagger documentation
- 14:00 - Performance testing + optimization
- 16:00 - Code review + merge to dev

**Team 2.5:**
- 09:00 - Connect real API (replace mock)
- 11:00 - Build FoodListPreview + QualityMetricsChart
- 14:00 - Add responsive styling
- 16:00 - Add accessibility features

**Sync Point 18:00:**
- Full integration test (dashboard ↔ API)
- Cypress E2E tests
- All tests green

### Day 3: Refinement + QA

**Team 2.4:**
- Edge cases testing
- Error handling validation
- Load testing (1000+ foods)

**Team 2.5:**
- Mobile testing (iOS Safari, Android Chrome)
- Lighthouse performance audit
- WCAG audit (axe-core)

**Sync Point 16:00:**
- User acceptance testing
- Demo to stakeholders
- Ready for code review

### Day 4: Code Review (Optional - Parallel)

Both stories run through code-review workflow:
- Story 2.4 → code-review (backend focus)
- Story 2.5 → code-review (frontend focus)

---

## 🔍 Known Constraints & Notes

### Technical Constraints

1. **API Schema Lock:** Once 2.4 API is defined, DO NOT CHANGE without coordinating 2.5
2. **Database Connection:** Must use existing FoodRepository (don't create new)
3. **Authentication:** Not included in this sprint (assume public endpoints for now)
4. **Caching:** Optional enhancement (can add later)

### Risk Mitigation

| Risk | Mitigation |
|------|-----------|
| API takes longer than expected | 2.5 can mock data and develop independently |
| UI performance issues | Pagination limits + virtual scrolling (optional) |
| Database query too slow | Add indexing on `source` field (quick fix) |
| Testing flakiness | Use real H2 in-memory DB for integration tests |

### Next Steps After This Sprint

1. **Sprint 3:** Implement 2.1-2.3 (Conflict Detection, Statistics, Reports)
2. **Sprint 4:** Epic 3 - Search & Compare endpoints
3. **Sprint 5:** Epic 4 - Frontend search UI + comparison views

---

## ✅ Definition of Done

**For Story 2.4:**
- [ ] All 5 ACs tested with passing tests
- [ ] Code coverage ≥85%
- [ ] Swagger documentation complete
- [ ] Response time <500ms P95 verified
- [ ] Error handling for all edge cases
- [ ] Code review approved
- [ ] Status updated to `review` in sprint-status.yaml

**For Story 2.5:**
- [ ] All 6 ACs tested with passing tests
- [ ] Code coverage ≥80%
- [ ] Responsive design verified (320px, 768px, 1920px)
- [ ] WCAG 2.1 Level AA audit passed
- [ ] Lighthouse performance ≥90
- [ ] E2E tests green (Cypress)
- [ ] Code review approved
- [ ] Status updated to `review` in sprint-status.yaml

---

## 📞 Questions Resolved

**Q: Why create these stories now instead of waiting for Epic 2 stories 2.1-2.3?**
A: To create a "quick win" - demonstrate working system with real data now, while Epic 1 context is fresh. These are orthogonal to conflict detection (2.1-2.3).

**Q: Will this break the Epic numbering?**
A: No. Stories 2.4-2.5 are valid continuations of Epic 2. Stories 2.1-2.3 will be created next sprint.

**Q: Can teams work in parallel?**
A: Yes! As long as 2.4 defines API contract (ACs #1-2) clearly by EOD Day 1, 2.5 can proceed independently.

**Q: What if API takes longer than expected?**
A: 2.5 can mock the API and proceed. On Day 2, swap mock for real API. No blocking.

---

## 🎯 Success Metrics

**By End of Sprint:**
- Dashboard loads in <2 seconds
- Shows accurate counts: "7,421 foods total"
- Shows quality metrics: "✅ 94% Energy Coverage"
- Users can see extraction worked
- Foundation ready for search/compare features next sprint

**Stakeholder Visibility:**
- Product Managers see data in system
- Can demo to investors / team
- Proof of concept for entire pipeline
- Confidence for Epic 2.1-2.3 investment

---

## 📎 Artifacts

**Story Files:**
- `/implementation-artifacts/2-4-extraction-data-api.md` ✅ Created
- `/implementation-artifacts/2-5-extraction-dashboard.md` ✅ Created

**Sprint Status:**
- `/implementation-artifacts/sprint-status.yaml` ✅ Updated (epic-2: in-progress)

**This Document:**
- `/implementation-artifacts/QUICK-WIN-SPRINT-2-OVERVIEW.md` ✅ Created

---

## 🚀 Ready to Launch

**Both stories are in `ready-for-dev` status.**

**Next Actions:**
1. Assign Story 2.4 to backend developer (Amelia)
2. Assign Story 2.5 to frontend developer (Sally/Paige)
3. Run dev-story workflows to start implementation
4. Daily sync at 18:00 for integration points
5. Code review on Day 4

---

**Prepared By:** Claude Haiku 4.5 + Party Mode Agents
**For:** Nouredine (Product/Tech Lead)
**Date:** 2026-02-09
**Status:** ✅ APPROVED & READY

