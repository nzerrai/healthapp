# 🚀 IMMEDIATE EXECUTION BRIEF

## Story 2.5: Extraction Dashboard

**To:** Sally (UX Designer) + Paige (Technical Writer)
**From:** Nouredine (Product Lead)
**Date:** 2026-02-09 00:00 UTC
**Priority:** 🔴 START NOW

---

## ⚡ Quick Start (5 minutes)

### Step 1: Read the Story (10 min)
```bash
cat _bmad-output/implementation-artifacts/2-5-extraction-dashboard.md
```

### Step 2: Start Dev Workflow (Immediately)
```bash
# In Claude Code or your IDE, invoke:
# dev-story 2-5-extraction-dashboard

# This will:
# - Load story context
# - Set up implementation guide
# - Create component structure
# - Get you ready to code
```

### Step 3: You Have Until Day 2 16:00 UTC
That's approximately 40 hours.

---

## 📋 What You're Building

**Interactive React Dashboard displaying:**
1. 4 Statistics Cards (responsive grid)
2. Source Breakdown Table (sortable)
3. Food List Preview (searchable + load more)
4. Quality Metrics Chart (interactive)

**Visual Design:**
```
┌─────────────────────────────────────────────────────┐
│  📊 Food Extraction Dashboard                       │
├─────────────────────────────────────────────────────┤
│  ┌──────────────┬──────────────┬──────────────┐    │
│  │   7,421      │  ✅ 94%      │  ✅ 89%      │    │
│  │   Foods      │  Energy      │  Nutrients   │    │
│  └──────────────┴──────────────┴──────────────┘    │
│                                                     │
│  156 duplicates merged → 7,421 unique              │
│                                                     │
│  ┌──────────────────────────────────────────────┐  │
│  │ Source Table:                                │  │
│  │ CNF    | 5,234 | 70.5%                       │  │
│  │ CoFID  | 2,987 | 40.2%                       │  │
│  └──────────────────────────────────────────────┘  │
│                                                     │
│  ┌──────────────────────────────────────────────┐  │
│  │ Foods Preview:                               │  │
│  │ Apple, raw    | CIQUAL | 52 kcal            │  │
│  │ Banana        | CNF    | 89 kcal            │  │
│  │ [Load More]                                  │  │
│  └──────────────────────────────────────────────┘  │
│                                                     │
│  ┌──────────────────────────────────────────────┐  │
│  │ Quality Metrics: [Interactive Line Chart]   │  │
│  └──────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────┘
```

---

## 📂 Components to Create (7 total + 1 API module)

### 1. ExtractionDashboard.tsx (Main Container)
```
Purpose: Main dashboard page component
Lines: ~300-400
Responsibilities:
  - Fetch data from API (/api/v1/foods/stats)
  - Manage dashboard state (loading, error, data)
  - Render all 4 sub-components
  - Handle API errors gracefully
```

### 2. StatisticsCard.tsx (Reusable Card)
```
Purpose: Display single statistic (4 variations)
Lines: ~150
Variations:
  - Total Foods Card (7,421 with source breakdown)
  - Energy Coverage Card (94% with checkmark)
  - Nutrient Coverage Card (89% with checkmark)
  - Deduplication Card (156 merged)
Props: title, value, unit, icon, status
```

### 3. StatisticsCard.module.css (Styling)
```
Purpose: Responsive grid layout + card styling
Lines: ~200
Breakpoints:
  - Desktop (1920px): 4-column grid
  - Tablet (768px): 2-column grid
  - Mobile (320px): 1-column stack
Features:
  - Flexbox/CSS Grid
  - Responsive spacing
  - Color coding (green for >90%, yellow 80-90%, red <80%)
```

### 4. SourceTable.tsx (Source Breakdown)
```
Purpose: Display foods by source
Lines: ~200
Features:
  - Sortable columns (click to sort)
  - Calculate % of total
  - Show "Last updated" timestamp
  - Show "N/A" for pending sources
Columns: Source | Count | % of Total
```

### 5. FoodListPreview.tsx (Foods List)
```
Purpose: Show first 10 foods with load more
Lines: ~250
Features:
  - Initial load: GET /api/v1/foods?limit=10
  - Search/filter by food name (client-side)
  - Load More button (fetch next 10)
  - Show pagination: "Showing 1-10 of 7,421"
  - Sortable columns
Columns: Food Name | Source | Energy (kcal) | Date
```

### 6. QualityMetricsChart.tsx (Chart)
```
Purpose: Visualize quality metrics
Lines: ~150
Library: recharts (lightweight React charts)
Features:
  - Line chart showing coverage by source
  - Color coding: Green (>90%), Yellow (80-90%), Red (<80%)
  - Interactive tooltips (hover for exact %)
  - Responsive sizing
Data: From /api/v1/foods/stats response
```

### 7. DashboardLayout.tsx (Layout)
```
Purpose: Page structure + responsive layout
Lines: ~100
Features:
  - Header with title
  - Main content area
  - Loading spinner
  - Error alert component
  - Keyboard navigation support
```

### 8. extractionApi.ts (API Client)
```
Purpose: Centralized API calls
Lines: ~50-100
Functions:
  - getExtractionStats() → fetch /api/v1/foods/stats
  - getFoods(limit, offset) → fetch /api/v1/foods?limit=...&offset=...
Error handling: Try/catch with user-friendly messages
```

---

## 🧪 Tests to Create (2 total)

### 1. ExtractionDashboard.test.tsx (Jest + React Testing Library)
```
Test: Component renders without crashing
Test: Loads statistics from API on mount
Test: Handles API errors gracefully
Test: Displays all 4 stat cards
Test: SourceTable sorting works
Test: Food list search/filter works
Test: Load More pagination works
Coverage Target: ≥80%
Run: npm test
```

### 2. extraction-dashboard.cy.ts (Cypress E2E)
```
Test: Full user journey (load → see stats → view foods → load more)
Test: Responsive on mobile viewport (320px)
Test: Click sort columns
Test: Search by food name
Test: Error recovery (API returns 500)
Coverage: User workflows
Run: npm run cypress:open
```

---

## 🎯 Acceptance Criteria (Must Pass)

- [ ] AC#1: Statistics cards display (responsive grid) ✅
- [ ] AC#2: Source breakdown table (sortable, % calculations) ✅
- [ ] AC#3: Food list preview (searchable, load more) ✅
- [ ] AC#4: Quality metrics chart (interactive, color-coded) ✅
- [ ] AC#5: Responsive & accessible (mobile-first, WCAG 2.1 AA) ✅
- [ ] AC#6: Real-time data (consumes Story 2.4 API) ✅

**All 6 ACs must be tested and passing before code review.**

---

## 🏗️ Architecture Rules (Non-Negotiable)

1. **Use TypeScript** - No `any` types, declare interfaces
2. **Functional Components** - React hooks, no class components
3. **CSS Modules** - Scoped to component, no global styles
4. **API client isolated** - All fetch calls in extractionApi.ts
5. **Error boundaries** - Wrap major sections
6. **Mobile-first** - Design for mobile, enhance for desktop
7. **Accessibility first** - Semantic HTML, ARIA labels, keyboard nav

---

## 📝 Implementation Strategy

### Phase 1: Layout + Mocking (Day 1 Morning)
```
1. Create ExtractionDashboard.tsx skeleton
2. Create StatisticsCard component (with mock data)
3. Create SourceTable component (with mock data)
4. Add responsive CSS
5. Get layout working on mobile/tablet/desktop
```

### Phase 2: Components (Day 1 Afternoon)
```
6. Create FoodListPreview.tsx
7. Create QualityMetricsChart.tsx
8. Create DashboardLayout.tsx
9. Create extractionApi.ts (with mock data still)
10. All components rendering with mock data
```

### Phase 3: Real API Integration (Day 2 Morning)
```
11. Replace mock data with real API calls (Story 2.4)
12. Handle loading states
13. Handle error states
14. Test with real backend running
```

### Phase 4: Testing & Polish (Day 2 Afternoon)
```
15. Write Jest tests
16. Write Cypress E2E tests
17. Mobile testing (real device or emulator)
18. Accessibility audit (axe-core)
19. Lighthouse performance audit
20. Final polish
```

---

## 🎨 Component Props Examples

### StatisticsCard.tsx
```typescript
interface StatisticsCardProps {
  title: string;        // e.g., "Total Foods"
  value: number;        // e.g., 7421
  unit?: string;        // e.g., "foods"
  percentage?: number;  // e.g., 94
  icon?: string;        // e.g., "📊"
  status?: 'good' | 'warning' | 'error';
}
```

### FoodListPreview.tsx
```typescript
interface FoodListPreviewProps {
  initialLimit?: number; // default 10
  data: Food[];
  onLoadMore: () => void;
  isLoading: boolean;
}
```

### QualityMetricsChart.tsx
```typescript
interface QualityMetricsChartProps {
  stats: {
    energyCoverage: number;
    nutrientCoverage: number;
    // ... other metrics
  };
  loading: boolean;
}
```

---

## ✅ Daily Checklist

**Day 1 Morning (09:00 UTC):**
- [ ] Story read and understood
- [ ] dev-story workflow started
- [ ] ExtractionDashboard skeleton created
- [ ] StatisticsCard components rendering with mock data
- [ ] CSS responsive grid working (desktop/tablet/mobile)

**Day 1 Afternoon (14:00 UTC):**
- [ ] SourceTable component complete
- [ ] FoodListPreview component complete
- [ ] QualityMetricsChart component complete
- [ ] All components rendering with mock data
- [ ] Layout responsive on all breakpoints

**Day 1 Evening (18:00 UTC) - SYNC POINT:**
- [ ] Amelia shares final API response schema
- [ ] You validate: Response structure matches needs
- [ ] Go/No-Go decision
- [ ] API contract locked ✅

**Day 2 Morning (09:00 UTC):**
- [ ] Replace mock data with real API (Story 2.4)
- [ ] Verify dashboard displays real data (7,421 foods, 94% energy, etc.)
- [ ] Error handling working
- [ ] Performance acceptable

**Day 2 Afternoon (14:00 UTC):**
- [ ] Jest tests all passing
- [ ] Cypress E2E tests all passing
- [ ] Lighthouse audit ≥90
- [ ] Mobile testing confirmed
- [ ] Accessibility audit passed

**Day 2 Late Afternoon (16:00 UTC):**
- [ ] Status updated to `review`
- [ ] Ready for code review

---

## 📱 Testing Checklist

**Responsive Design:**
- [ ] Desktop (1920px): 4-column grid, full layout
- [ ] Tablet (768px): 2-column grid, comfortable spacing
- [ ] Mobile (320px): 1-column stack, all readable
- [ ] Landscape (1024px x 600px): Still usable

**Accessibility (WCAG 2.1 Level AA):**
- [ ] Semantic HTML (button, table, header tags)
- [ ] ARIA labels where needed
- [ ] Color contrast ratio ≥4.5:1
- [ ] Keyboard navigation works (Tab, Enter, Escape)
- [ ] Focus indicators visible

**Performance:**
- [ ] Lighthouse score ≥90
- [ ] First Contentful Paint <1.5s
- [ ] Time to Interactive <2.5s
- [ ] Cumulative Layout Shift <0.1

**API Integration:**
- [ ] Dashboard loads data on mount
- [ ] No CORS errors
- [ ] Error handling for 500s
- [ ] Loading spinner shows while fetching
- [ ] Displays real data correctly

---

## 🚨 Common Pitfalls (Avoid!)

❌ **Don't do this:**
- Use `any` types in TypeScript
- Hardcode API URLs (use env vars)
- Fetch data in render
- Skip error handling
- Forget mobile responsive
- Use global CSS (breaks components)
- Skip accessibility features
- Class components instead of hooks

✅ **Do this instead:**
- Type all props with interfaces
- Use environment variables for API base URL
- Fetch in useEffect with cleanup
- Wrap in try/catch, show user-friendly errors
- Mobile-first CSS with media queries
- CSS Modules for scoped styling
- Semantic HTML + ARIA labels
- Functional components with React hooks

---

## 📞 You Need Help?

**Design Question?**
- Check story: `2-5-extraction-dashboard.md`
- Check UX specs: `ux-features-mvp.md`
- Ask Sally: Need visual guidance

**Technical Question?**
- Check architecture: `architecture-mvp.md`
- Ask Winston: Need design patterns
- Ask Paige: Need docs

**Blocker?**
- Report immediately (don't wait for 18:00 sync)
- Update: SPRINT-2-PROGRESS-TRACKER.md
- Notify: Nouredine + team

**Code Review Ready?**
- Run: `cat SPRINT-2-COMMANDS.md | grep -A 50 "Frontend Pre-Review"`
- Verify all ✅ boxes
- Mark story as `review`

---

## 🎯 Success = This Works

```bash
# By Day 2 16:00 UTC, these should work:

# ✅ Dashboard runs locally
npm start
# Opens http://localhost:3000/dashboard/extraction

# ✅ Dashboard displays real data
# Shows: 7,421 foods, 94% energy, 89% nutrients, 156 merged

# ✅ Tables sortable
# Click column header, data sorts

# ✅ Search works
# Type in search box, foods filter

# ✅ Load More works
# Button shows next 10 foods

# ✅ Mobile responsive
# Works on 320px (mobile), 768px (tablet), 1920px (desktop)

# ✅ All tests passing
npm test

# ✅ E2E tests passing
npm run cypress:run

# ✅ Accessibility audit
npx axe-core http://localhost:3000/dashboard

# ✅ Lighthouse score ≥90
npm run lighthouse
```

---

## 📋 Final Checklist Before Starting

- [ ] Story file read and understood
- [ ] Acceptance criteria clear (6 ACs)
- [ ] Components to create identified (7 + 1 API)
- [ ] Tests to create identified (2 files)
- [ ] Design mockup clear (visual layout understood)
- [ ] API contract from Story 2.4 expected at Day 1 18:00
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
**Assigned to:** Sally (UX) + Paige (Docs)
**Start time:** NOW (2026-02-09 00:00 UTC)
**Deadline:** 2026-02-11 16:00 UTC (Code Review)

**Questions?** Ask before you start. No surprises mid-sprint.

---

## 🤝 Coordination with Backend (Amelia)

**Day 1 18:00 UTC Sync:**
1. Amelia shares: Final API response schema (JSON examples)
2. You validate: Matches what dashboard needs
3. Action: Update extractionApi.ts with real endpoints
4. Decision: Proceed with Integration or adjust API?

**Day 2 10:00 UTC Integration Test:**
1. You: Start backend locally
2. You: Update API base URL to http://localhost:8080
3. You: Refresh dashboard
4. Verify: Real data displays correctly
5. Decision: Any adjustments needed?

---

**Working Together = Better Sprint**

