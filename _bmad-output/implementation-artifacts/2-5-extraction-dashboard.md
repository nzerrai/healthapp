# Story 2.5: Extraction Dashboard

Status: ready-for-dev

## Quick Win: Data Visibility Sprint

This story is part of the **Data Visibility Quick Win** - a fast-tracked feature to expose extracted food data and quality metrics through a React dashboard UI.

**Associated Story:** 2.4 (Extraction Data API - backend APIs consumed by this dashboard)

---

## Story

As a **Stakeholder/Product Manager**,
I want **a dashboard displaying extraction statistics and food data**,
So that **I can see real data in the system and validate that extraction is working**.

---

## Acceptance Criteria

### AC#1: Extraction Statistics Cards

**Given** the dashboard loads
**When** the user views the dashboard
**Then**
- 4 main statistic cards are displayed:
  1. **Total Foods Extracted** - Large number with source breakdown (CNF: 5.2K, CoFID: 3K, etc.)
  2. **Energy Coverage** - Percentage with checkmark (✅ 94%)
  3. **Nutrient Coverage** - Percentage with checkmark (✅ 89%)
  4. **Deduplication Stats** - "156 duplicates merged into single records"
- Cards are responsive (stack vertically on mobile, grid on desktop)
- Cards fetch data from GET /api/v1/foods/stats endpoint (Story 2.4)

**Visual Layout:**
```
┌─────────────────────────────────────────┐
│ 📊 Food Extraction Dashboard            │
├──────────────┬──────────────┬──────────┐│
│ 7,421 Foods  │ ✅ 94%       │ ✅ 89%   ││
│ Total        │ Energy       │ Nutrients││
│ (Details)    │ Coverage     │ Coverage ││
├──────────────┴──────────────┴──────────┤│
│ 156 duplicates merged → 7,421 unique   ││
└──────────────────────────────────────────┘
```

### AC#2: Source Breakdown Table

**Given** dashboard is displayed
**When** user looks for source details
**Then**
- Table shows data per source:
  - Source | Count | % of Total
  - CNF | 5,234 | 70.5%
  - CoFID | 2,987 | 40.2%
  - CIQUAL | (pending) | 0%
  - USDA | (pending) | 0%
  - PFAF | (pending) | 0%
  - Duke's | (pending) | 0%
- Table is sortable by Count (descending default)
- Shows data freshness: "Last updated: 2026-02-09 10:30 UTC"

### AC#3: Food List Preview

**Given** user wants to see actual food data
**When** user scrolls to "Foods Preview" section
**Then**
- Table displays first 10 foods from database:
  - Food Name | Source | Energy (kcal) | Extraction Date
  - Apple, raw | CIQUAL | 52 | 2026-02-09
  - Banana | CNF | 89 | 2026-02-09
  - etc.
- Table is sortable and searchable
- Pagination: "Showing 1-10 of 7,421"
- "Load More" button fetches next 10 foods
- Fetches from GET /api/v1/foods endpoint (Story 2.4)

### AC#4: Quality Metrics Visualization

**Given** user wants to understand data quality
**When** user views dashboard
**Then**
- Line chart or progress bars showing:
  - Energy coverage by source (CNF: 98%, CoFID: 92%, etc.)
  - Nutrient coverage by type (Protein: 92%, Vitamin A: 78%, etc.)
- Chart is interactive (hover shows exact %)
- Visual: Green for >90%, Yellow for 80-90%, Red for <80%

### AC#5: Responsive & Accessible

**Given** user accesses dashboard on any device
**When** dashboard loads
**Then**
- Mobile (320px): Cards stack vertically, tables scroll horizontally
- Tablet (768px): 2-column layout
- Desktop (1920px): Full 4-column card layout
- WCAG 2.1 Level AA: Proper color contrast, semantic HTML, keyboard navigation
- Loading states show spinners
- Error states show clear messages

### AC#6: Real-Time Data

**Given** new extraction completes
**When** user refreshes dashboard
**Then**
- All statistics update to latest values
- No manual cache clearing needed
- "Last refreshed" timestamp updates

---

## Tasks / Subtasks

### Task 1: React Component Structure (AC#1, #5)
- [ ] 1.1 Create ExtractionDashboard.tsx (main component)
- [ ] 1.2 Create StatisticsCard.tsx (reusable card component)
- [ ] 1.3 Create StatisticsCard.module.css (responsive styling)
- [ ] 1.4 Implement mobile/tablet/desktop breakpoints
- [ ] 1.5 Add loading state (spinner) while fetching
- [ ] 1.6 Add error boundary for failed API calls

### Task 2: Statistics Cards (AC#1)
- [ ] 2.1 Create card for Total Foods (with source breakdown tooltip)
- [ ] 2.2 Create card for Energy Coverage (%)
- [ ] 2.3 Create card for Nutrient Coverage (%)
- [ ] 2.4 Create card for Deduplication Stats
- [ ] 2.5 Fetch /api/v1/foods/stats endpoint
- [ ] 2.6 Format numbers with thousand separators (7,421 not 7421)
- [ ] 2.7 Add green checkmarks for coverage metrics

### Task 3: Source Breakdown Table (AC#2)
- [ ] 3.1 Create SourceTable.tsx component
- [ ] 3.2 Display all 6 sources with counts
- [ ] 3.3 Calculate % of total for each source
- [ ] 3.4 Implement sorting (click header to sort)
- [ ] 3.5 Show "Last updated" timestamp
- [ ] 3.6 Add "N/A" for pending sources (USDA, PFAF, Duke's)

### Task 4: Food List Preview (AC#3)
- [ ] 4.1 Create FoodListPreview.tsx component
- [ ] 4.2 Fetch initial 10 foods from /api/v1/foods?limit=10
- [ ] 4.3 Create FoodTable.tsx (reusable table)
- [ ] 4.4 Implement sorting (click column header)
- [ ] 4.5 Implement client-side search (filter by name)
- [ ] 4.6 Add "Load More" button to fetch next 10
- [ ] 4.7 Show pagination: "Showing X-Y of Z foods"

### Task 5: Quality Metrics Visualization (AC#4)
- [ ] 5.1 Choose chart library (recharts recommended)
- [ ] 5.2 Create QualityMetricsChart.tsx component
- [ ] 5.3 Render line chart for coverage by source
- [ ] 5.4 Add color coding: Green (>90%), Yellow (80-90%), Red (<80%)
- [ ] 5.5 Add interactive tooltips (hover for exact %)
- [ ] 5.6 Make chart responsive

### Task 6: Layout & Styling (AC#5)
- [ ] 6.1 Create DashboardLayout.tsx with header/sidebar
- [ ] 6.2 Add header: "Food Extraction Dashboard"
- [ ] 6.3 Implement CSS Grid for responsive layout
- [ ] 6.4 Add mobile hamburger menu (if sidebar)
- [ ] 6.5 Ensure WCAG 2.1 Level AA compliance
- [ ] 6.6 Add keyboard navigation (Tab, Enter, Escape)

### Task 7: Error Handling & States (AC#5, #6)
- [ ] 7.1 Add loading spinner component
- [ ] 7.2 Add error message component (red alert)
- [ ] 7.3 Handle API 500 errors gracefully
- [ ] 7.4 Show stale data warning if >1 hour old
- [ ] 7.5 Add refresh button (manual data refresh)
- [ ] 7.6 Add error retry logic

### Task 8: Testing (AC#1-6)
- [ ] 8.1 Create ExtractionDashboard.test.tsx (unit + integration tests)
  - [ ] 8.1a Test renders without crashing
  - [ ] 8.1b Test loads statistics from API
  - [ ] 8.1c Test handles API error gracefully
  - [ ] 8.1d Test displays all 4 cards
  - [ ] 8.1e Test sorting in tables
  - [ ] 8.1f Test search functionality
- [ ] 8.2 Create Cypress E2E tests
  - [ ] 8.2a Test full user journey: load dashboard → see stats → view foods → load more
  - [ ] 8.2c Test responsive behavior on mobile viewport
  - [ ] 8.2d Test error recovery
- [ ] 8.3 Lighthouse performance test: ≥90 score
- [ ] 8.4 Test coverage ≥80%

### Task 9: Documentation (AC#6)
- [ ] 9.1 Add component prop documentation (JSDoc)
- [ ] 9.2 Add usage examples in README.md
- [ ] 9.3 Document API contract (what endpoints needed)
- [ ] 9.4 Document environment variables (if any)

---

## Dev Notes

### Architecture & Patterns

- **Framework:** React 18.x with TypeScript
- **State Management:** React hooks (useState, useEffect)
- **Data Fetching:** Fetch API or Axios
- **Styling:** CSS Modules (scoped to components)
- **Chart Library:** recharts (lightweight, React-friendly)
- **Testing:** Jest + React Testing Library + Cypress

### Source Code Structure

**Primary Files to Create:**
- `src/components/ExtractionDashboard/ExtractionDashboard.tsx` (300-400 lines)
- `src/components/ExtractionDashboard/StatisticsCard.tsx` (150 lines)
- `src/components/ExtractionDashboard/StatisticsCard.module.css` (200 lines)
- `src/components/ExtractionDashboard/SourceTable.tsx` (200 lines)
- `src/components/ExtractionDashboard/FoodListPreview.tsx` (250 lines)
- `src/components/ExtractionDashboard/QualityMetricsChart.tsx` (150 lines)
- `src/components/ExtractionDashboard/DashboardLayout.tsx` (100 lines)
- `src/api/extractionApi.ts` (50-100 lines - API client functions)

**Styles:**
- `src/components/ExtractionDashboard/*.module.css` (~500 lines total)

**Tests:**
- `src/components/ExtractionDashboard/ExtractionDashboard.test.tsx` (200-300 lines)
- `src/e2e/extraction-dashboard.cy.ts` (150-200 lines)

### Testing Standards

- **Unit Tests:** Jest + React Testing Library
  - Test component render with mock API
  - Test user interactions (sorting, searching, loading more)
  - Test error states
- **Integration Tests:** Mock API responses, test data flow
- **E2E Tests:** Cypress - full user journey on real localhost
- **Performance:** Lighthouse ≥90 for dashboard route
- **Accessibility:** axe-core plugin in tests

### Key Implementation Details

**API Integration:**
```typescript
// src/api/extractionApi.ts
export const getExtractionStats = async () => {
  const response = await fetch('/api/v1/foods/stats');
  return response.json();
};

export const getFoods = async (limit = 10, offset = 0) => {
  const response = await fetch(`/api/v1/foods?limit=${limit}&offset=${offset}`);
  return response.json();
};
```

**Component Structure:**
```tsx
// ExtractionDashboard.tsx
export const ExtractionDashboard = () => {
  const [stats, setStats] = useState(null);
  const [foods, setFoods] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    try {
      const statsData = await getExtractionStats();
      setStats(statsData);
    } catch (e) {
      setError(e.message);
    } finally {
      setIsLoading(false);
    }
  };

  if (isLoading) return <LoadingSpinner />;
  if (error) return <ErrorAlert message={error} />;

  return (
    <DashboardLayout>
      <StatisticsCards stats={stats} />
      <SourceTable stats={stats} />
      <FoodListPreview foods={foods} />
      <QualityMetricsChart stats={stats} />
    </DashboardLayout>
  );
};
```

**Responsive CSS:**
```css
/* StatisticsCard.module.css */
.cardGrid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1.5rem;
  padding: 2rem;
}

@media (max-width: 768px) {
  .cardGrid {
    grid-template-columns: 1fr;
    padding: 1rem;
  }
}
```

### Potential Risks & Mitigations

| Risk | Mitigation |
|------|-----------|
| API slow (>2s to respond) | Add timeout 10s, show partial data, cache for 1min |
| Large food list (7K+ items) | Pagination with "Load More", virtual scrolling (optional) |
| Stale data if no refresh | Show "Last updated" time, add refresh button |
| Mobile layout breaks | Test on iPhone 12, Galaxy S21 with Cypress |
| API returns 500 error | Show user-friendly error, retry button, fallback empty state |
| Accessibility issues | Use axe-core in tests, manual WCAG review |

---

## Dev Context & Guardrails

### Critical Implementation Rules

1. **Always use TypeScript** - No `any` types, declare interfaces for API responses
2. **Never fetch on component mount without cleanup** - Use proper useEffect dependencies
3. **All API calls must handle errors** - No silent failures
4. **Mobile-first approach** - Design for mobile, enhance for desktop
5. **Accessibility first** - Semantic HTML, ARIA labels, keyboard navigation
6. **Test before shipping** - Run Jest + Cypress before marking done

### Architecture Compliance

**Per architecture-mvp.md:**
- React components use functional style (hooks)
- Data fetching isolated in API module
- Error boundaries wrap major sections
- CSS Modules for component-scoped styling
- TypeScript for type safety

### Project Structure Notes

**Verified Structure:**
```
src/
├── components/
│   ├── ExtractionDashboard/           ← New folder
│   │   ├── ExtractionDashboard.tsx    (NEW)
│   │   ├── ExtractionDashboard.test.tsx (NEW)
│   │   ├── StatisticsCard.tsx         (NEW)
│   │   ├── StatisticsCard.module.css  (NEW)
│   │   ├── SourceTable.tsx            (NEW)
│   │   ├── FoodListPreview.tsx        (NEW)
│   │   ├── QualityMetricsChart.tsx    (NEW)
│   │   └── DashboardLayout.tsx        (NEW)
├── api/
│   └── extractionApi.ts               (NEW)
├── e2e/
│   └── extraction-dashboard.cy.ts     (NEW)
```

---

## Context from Previous Stories

### Story 2.4 Intelligence (Extraction Data API)

**Learnings:**
- API endpoints: GET /api/v1/foods, GET /api/v1/foods/stats
- Response formats fully documented in Story 2.4
- Statistics include: totalFoods, foodsBySource, qualityMetrics, deduplicationStats
- Pagination: default limit=20, max=100
- Source filtering: CNF, CoFID, CIQUAL, USDA, PFAF, Duke's

**Integration Pattern:**
- Fetch from http://localhost:8080/api/v1/foods/stats
- Expected response structure in Story 2.4 AC#2
- Handle 500 errors with fallback empty state
- Add "Last updated" from `lastExtractionDate` in response

**Frontend Libraries to Use:**
- recharts for charts (already in most React projects)
- TypeScript interfaces for API responses

---

## References

- [Story 2.4: Extraction Data API](2-4-extraction-data-api.md) - API contract & endpoints
- [Architecture: React Component Patterns](story-context: architecture-mvp.md#frontend-patterns)
- [UX Features MVP: Dashboard Design](story-context: ux-features-mvp.md#extraction-dashboard)
- [Recharts Documentation](https://recharts.org/)
- [React Testing Library Docs](https://testing-library.com/docs/react-testing-library/intro)
- [Cypress Getting Started](https://docs.cypress.io/)

---

## Dev Agent Record

### Agent Model Used

Claude Haiku 4.5 (claude-haiku-4-5-20251001)

### Status

**Created:** 2026-02-09
**Epic:** 2 (Data Quality & Conflict Detection Engine - Extended)
**Type:** Quick Win - Data Visibility Sprint (Frontend)
**Ready for Implementation:** ✅ YES

### Completion Notes

None yet - Story just created.

### File List

**To Be Created (9 files):**
- ExtractionDashboard.tsx
- StatisticsCard.tsx
- StatisticsCard.module.css
- SourceTable.tsx
- FoodListPreview.tsx
- QualityMetricsChart.tsx
- DashboardLayout.tsx
- extractionApi.ts
- extraction-dashboard.cy.ts (E2E test)

**To Be Created - Tests (1 file):**
- ExtractionDashboard.test.tsx

**Total:** 10 files (7 components + 1 API module + 1 E2E + 1 test)

