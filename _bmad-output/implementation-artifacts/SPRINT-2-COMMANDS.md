# Sprint 2 Quick Win - Essential Commands

**Use these commands to track Sprint 2 progress**

---

## 📊 View Current Status

### Quick Status Check (30 seconds)
```bash
# View overall sprint status
cat SPRINT-2-STATUS-BOARD.md | head -50

# View progress tracker
cat SPRINT-2-PROGRESS-TRACKER.md | head -80
```

### Detailed Metrics
```bash
# Story 2.4 Backend Progress
grep -A 20 "### Story 2.4" SPRINT-2-PROGRESS-TRACKER.md

# Story 2.5 Frontend Progress
grep -A 20 "### Story 2.5" SPRINT-2-PROGRESS-TRACKER.md

# Risk tracker
grep -A 15 "## 🚨 Risk Tracker" SPRINT-2-PROGRESS-TRACKER.md
```

---

## 📁 Check File Creation Progress

### Backend (Story 2.4) - Has Amelia started?
```bash
# Check if backend files created
ls -la src/main/java/com/healthapp/adapter/inbound/rest/FoodRestController.java 2>/dev/null && echo "✅ Controller started" || echo "⏳ Not started yet"

# Check DTO creation
ls -la src/main/java/com/healthapp/adapter/inbound/rest/dto/ 2>/dev/null | wc -l

# Check service creation
ls -la src/main/java/com/healthapp/domain/service/ExtractionStatisticsService.java 2>/dev/null && echo "✅ Service started" || echo "⏳ Not started yet"
```

### Frontend (Story 2.5) - Has Sally started?
```bash
# Check if dashboard created
ls -la src/components/ExtractionDashboard/ 2>/dev/null | wc -l

# Check components
ls -la src/components/ExtractionDashboard/*.tsx 2>/dev/null | wc -l

# Check tests
ls -la src/components/ExtractionDashboard/*.test.tsx 2>/dev/null && echo "✅ Tests started" || echo "⏳ Not started yet"
```

---

## 🧪 Check Test Status

### Backend Tests
```bash
# Run tests for Story 2.4
mvn test -Dtest="FoodRestControllerTest,ExtractionStatisticsServiceTest" -q

# Check coverage
mvn clean jacoco:report && cat target/site/jacoco/index.html | grep -i coverage
```

### Frontend Tests
```bash
# Run tests for Story 2.5
npm test -- --testPathPattern="ExtractionDashboard"

# Run Cypress tests
npm run cypress:open

# Check coverage
npm run test:coverage
```

---

## 📝 Update Progress Tracker

### Daily EOD (18:00 UTC)
```bash
# Open tracker and update with:
# 1. Completed tasks today
# 2. Current blockers
# 3. Tomorrow's plan
# 4. Test status

vim SPRINT-2-PROGRESS-TRACKER.md

# Or use this template:
cat << 'EOF' >> SPRINT-2-PROGRESS-TRACKER.md

## Daily Update - [DATE] 18:00 UTC

**Story 2.4 (Backend - Amelia):**
- [x] Task 1: [DONE/IN-PROGRESS/BLOCKED]
- [ ] Task 2: [DONE/IN-PROGRESS/BLOCKED]
- Blockers: [None / describe]
- Tests Passing: [X/X]
- Coverage: [X%]

**Story 2.5 (Frontend - Sally + Paige):**
- [x] Component 1: [DONE/IN-PROGRESS/BLOCKED]
- [ ] Component 2: [DONE/IN-PROGRESS/BLOCKED]
- Blockers: [None / describe]
- Tests Passing: [X/X]
- Coverage: [X%]

**Sync Notes:**
- API Contract: [Status]
- Integration Status: [Status]
- Go/No-Go Decision: [TBD/GO/NO-GO]

EOF
```

---

## 🔍 Real-Time Checks

### Is Backend Online?
```bash
# Check if API server running
curl -s http://localhost:8080/api/v1/foods || echo "Backend not running"

# Check API response
curl -s http://localhost:8080/api/v1/foods/stats | jq . || echo "API not ready"

# Check Swagger UI
curl -s http://localhost:8080/swagger-ui.html | grep -q "openapi" && echo "✅ Swagger available" || echo "❌ Swagger not ready"
```

### Is Frontend Online?
```bash
# Check if frontend running
curl -s http://localhost:3000/dashboard/extraction | grep -q "Dashboard" && echo "✅ Frontend running" || echo "❌ Frontend not running"

# Check build status
npm run build 2>&1 | tail -5

# Check for console errors
npm start 2>&1 | grep -i error | head -5
```

---

## 🚨 Blocker Escalation

### Report Blocker
```bash
# Add to risk tracker immediately
cat << 'EOF' >> SPRINT-2-PROGRESS-TRACKER.md

### 🚨 NEW BLOCKER - [Time]
**Owner:** [Amelia/Sally/Paige]
**Issue:** [Describe problem]
**Impact:** [What breaks]
**Action:** [What's needed to unblock]
**Status:** Escalated to [Winston/Bob/Nouredine]

EOF

# Notify team
echo "⚠️  BLOCKER: [Issue description]" | mail -s "SPRINT-2 BLOCKER" amelia@team sally@team paige@team
```

---

## 🎯 Pre-Review Checklist

### Day 2 before code review (15:00 UTC)

**Backend (2.4):**
```bash
# Run this checklist
cat << 'EOF'
✅ Backend Pre-Review Checklist

Story: 2.4-extraction-data-api
Date: [TODAY]
Dev: Amelia

Coverage Check:
  [ ] Test coverage ≥85%
      mvn clean jacoco:report

Functionality Check:
  [ ] GET /api/v1/foods returns paginated data
      curl http://localhost:8080/api/v1/foods | jq .
  [ ] GET /api/v1/foods/stats returns stats
      curl http://localhost:8080/api/v1/foods/stats | jq .
  [ ] Source filtering works
      curl "http://localhost:8080/api/v1/foods?source=CNF" | jq .
  [ ] Swagger UI shows endpoints
      curl http://localhost:8080/swagger-ui.html

Performance Check:
  [ ] Response time <500ms verified
      ab -n 100 http://localhost:8080/api/v1/foods/

Testing Check:
  [ ] All unit tests passing
      mvn test
  [ ] All integration tests passing
      mvn verify

Code Quality Check:
  [ ] No TODO comments
  [ ] No System.out.println
  [ ] No test code in main
  [ ] Proper error handling

Ready for Code Review: [ ] YES / [ ] NO
EOF
```

**Frontend (2.5):**
```bash
# Run this checklist
cat << 'EOF'
✅ Frontend Pre-Review Checklist

Story: 2.5-extraction-dashboard
Date: [TODAY]
Dev: Sally + Paige

Coverage Check:
  [ ] Test coverage ≥80%
      npm run test:coverage

Functionality Check:
  [ ] Dashboard displays 4 stat cards
  [ ] Source table shows breakdown
  [ ] Food list preview works
  [ ] Quality chart renders
  [ ] Load More pagination works

Responsive Check:
  [ ] Desktop (1920px): Works
  [ ] Tablet (768px): Works
  [ ] Mobile (320px): Works

Accessibility Check:
  [ ] WCAG 2.1 Level AA audit passed
      npx axe-core https://localhost:3000/dashboard

Performance Check:
  [ ] Lighthouse score ≥90
      npm run lighthouse

Testing Check:
  [ ] Jest tests passing
      npm test
  [ ] Cypress E2E tests passing
      npm run cypress:run

Code Quality Check:
  [ ] No console.log in production code
  [ ] No TypeScript any types
  [ ] No hardcoded API URLs

Ready for Code Review: [ ] YES / [ ] NO
EOF
```

---

## 📊 Generate Sprint Report

### Summary Report (for stakeholders)
```bash
cat << 'EOF' > SPRINT-2-FINAL-REPORT.md
# Sprint 2 Quick Win - Final Report

**Date:** [Sprint End Date]
**Duration:** 3-4 days
**Status:** ✅ COMPLETE / 🟡 IN-PROGRESS / ❌ BLOCKED

## Deliverables

### Story 2.4: Extraction Data API
- Status: ✅ DONE / 🟡 IN-PROGRESS / ❌ BLOCKED
- Files: 5/5 created
- Tests: 3/3 passing
- Coverage: X%
- Endpoints: 2/2 live

### Story 2.5: Extraction Dashboard
- Status: ✅ DONE / 🟡 IN-PROGRESS / ❌ BLOCKED
- Components: 7/7 created
- Tests: 2/2 passing
- Coverage: X%
- Lighthouse: X/100

## Metrics

- Total Lines of Code: X
- Test Coverage (Backend): X%
- Test Coverage (Frontend): X%
- Performance (Response Time): X ms
- Accessibility Score: WCAG X
- Mobile Responsive: YES/NO

## Blockers

- None / List any remaining issues

## Next Steps

- Move to Code Review (Day 3)
- Address feedback
- Merge to dev branch
- Demo to stakeholders

EOF

cat SPRINT-2-FINAL-REPORT.md
```

---

## 🚀 Quick Commands Reference

```bash
# Check everything in 10 seconds
echo "=== SPRINT 2 STATUS ===" && \
echo "Backend: $(ls src/main/java/com/healthapp/adapter/inbound/rest/FoodRestController.java 2>/dev/null && echo '✅ Started' || echo '⏳ Not Started')" && \
echo "Frontend: $(ls src/components/ExtractionDashboard/*.tsx 2>/dev/null | wc -l) components" && \
echo "API: $(curl -s http://localhost:8080/api/v1/foods 2>/dev/null | head -c 50 || echo 'Not running')" && \
echo "Dashboard: $(curl -s http://localhost:3000/dashboard/extraction 2>/dev/null | grep -q 'Dashboard' && echo '✅ Running' || echo 'Not running')"

# Full status snapshot
cat SPRINT-2-STATUS-BOARD.md && echo "" && grep "Daily Update" SPRINT-2-PROGRESS-TRACKER.md | tail -1

# Test report
echo "Backend Tests:" && mvn test -q 2>&1 | tail -3 && \
echo "Frontend Tests:" && npm test -- --passWithNoTests 2>&1 | tail -3
```

---

## 📞 When to Use These Commands

| When | Command | Purpose |
|------|---------|---------|
| Morning standup | `cat SPRINT-2-STATUS-BOARD.md \| head -50` | See overnight progress |
| Mid-day check | `curl http://localhost:8080/api/v1/foods` | Verify backend running |
| After dev work | Run pre-review checklist | Verify quality before commit |
| End of day | Update PROGRESS-TRACKER.md | Log daily status |
| Emergency | Run blocker escalation | Report blockers immediately |
| Day 2 15:00 | Run pre-review checklist | Ready for code review? |
| Sprint end | Generate final report | Stakeholder communication |

---

## 🎯 TL;DR Commands

```bash
# See current status (30 sec)
head -50 SPRINT-2-STATUS-BOARD.md

# Check if anyone started coding (10 sec)
ls -la src/main/java/com/healthapp/adapter/inbound/rest/FoodRestController.java

# Run all tests (5 min)
mvn test && npm test

# Pre-review checklist (15 min)
# Use checklist from "Pre-Review" section above

# Full status snapshot (1 min)
tail -50 SPRINT-2-PROGRESS-TRACKER.md
```

---

**For Nouredine: Copy these commands to your clipboard and run as needed to track sprint progress.**

