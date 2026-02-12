---
stepsCompleted: ['step-01-validate-prerequisites', 'step-02-design-epics', 'step-03-create-stories', 'step-04-final-validation']
inputDocuments:
  - '_bmad-output/planning-artifacts/prd/index.md'
  - '_bmad-output/planning-artifacts/prd/success-criteria.md'
  - '_bmad-output/planning-artifacts/prd/product-scope.md'
  - '_bmad-output/planning-artifacts/prd/journey-requirements-summary.md'
  - '_bmad-output/planning-artifacts/prd/domain-specific-requirements-scientificnutrition-data.md'
  - '_bmad-output/planning-artifacts/architecture-mvp.md'
  - '_bmad-output/planning-artifacts/ux-features-mvp.md'
reviewedBy:
  - 'Winston (Architect)'
  - 'John (Product Manager)'
  - 'Bob (Scrum Master)'
approvalDate: '2026-02-07'
validationCompletedDate: '2026-02-07'
workflowStatus: 'COMPLETED'
readyForDevelopment: true
---

# healthapp - Epic Breakdown

## Overview

This document provides the complete epic and story breakdown for healthapp, decomposing the requirements from the PRD, UX Design, and Architecture into implementable stories.

## Requirements Inventory

### Functional Requirements

**Backend/Data Pipeline:**
- **FR1:** Extract data from 6 sources (Ciqual, USDA, CNF, CoFID, PFAF, Duke's) monthly via Spring Batch jobs
- **FR2:** Store unified data in PostgreSQL with 7 tables (foods, nutrients, food_nutrients, phytochemicals, food_phytochemicals, conflicts, extraction_jobs)
- **FR3:** Detect conflicts automatically when variance >10% between sources
- **FR4:** Provide REST API endpoints (GET /api/v1/foods, POST /api/v1/foods/compare, POST /api/v1/recipes/calculate, GET /api/v1/conflicts, GET /api/v1/phytochemicals)
- **FR5:** Generate OpenAPI 3.0 documentation with JavaScript/Python examples
- **FR6:** Version releases as v2026.01, v2026.02, etc. with detailed logging in extraction_jobs table

**Frontend/UI:**
- **FR7:** Provide search interface with autocomplete and source filtering (UC-001)
- **FR8:** Enable side-by-side comparison of up to 4 foods with 20+ nutrients displayed (UC-006)
- **FR9:** Display divergences visually with color-coded alerts (red/orange) (UC-010)
- **FR10:** Provide recipe calculator with ingredient entry, quantities, and automatic nutritional totals (UC-014)
- **FR11:** Generate academic citations in APA, IEEE, Vancouver formats with full data lineage (Innovation #100)
- **FR12:** Export data to CSV/PDF formats for reports and statistical analysis (UC-027)
- **FR13:** Display complete data lineage: source, methodology, extraction date, confidence score (UC-023)
- **FR14:** Enable favorites management for recipes and frequently used foods (UC-029)
- **FR15:** Display interactive radar charts for multi-dimensional visualizations (UC-008)
- **FR16:** Search phytochemicals/bioactive compounds from Duke's database (UC-003)
- **FR17:** Provide quick onboarding tutorial for new users

**Operations & DevOps:**
- **FR18:** Monitor source health proactively with weekly validation scripts and Slack alerts (UC-OPS-001)
- **FR19:** Version adapters with current + legacy support for gradual migration (UC-OPS-002)
- **FR20:** Implement fallback priority strategy (minimum 4/6 sources, Ciqual + USDA as baseline) (UC-OPS-003)
- **FR21:** Provide admin conflict resolution dashboard for investigating divergences >10% (UC-OPS-004)
- **FR22:** Display source health dashboard with real-time status per source (UC-OPS-005)
- **FR23:** Implement retry logic with exponential backoff for rate limiting (429 errors)
- **FR24:** Perform daily PostgreSQL snapshots for data backup and rollback capability

**Data Quality & Validation:**
- **FR25:** Calculate statistical validation metrics (mean, median, std deviation) for multi-source aggregation (REQ-SCI-001)
- **FR26:** Flag outliers automatically (>3 standard deviations from mean)
- **FR27:** Generate monthly quality reports with extraction stats, conflict metrics, and data freshness (REQ-SCI-003)
- **FR28:** Provide confidence intervals (95%) for aggregated nutritional values
- **FR29:** Track data lineage metadata: source name, measurement methodology, extraction date, confidence score, release version (REQ-SCI-002)

### Non-Functional Requirements

**Performance:**
- **NFR1:** API response time <500ms P95 for all endpoints
- **NFR2:** PostgreSQL query time <200ms P95
- **NFR3:** Frontend load time <2s P95
- **NFR4:** Redis cache hit rate ≥70% for frequent searches
- **NFR5:** Batch CSV exports of 1,000 foods complete in <5s (REQ-SCI-007)

**Reliability & Uptime:**
- **NFR6:** API uptime ≥99% (monitored via UptimeRobot)
- **NFR7:** API error rate <1% for all requests
- **NFR8:** Zero critical bugs that block user journeys (Web App or API)
- **NFR9:** Extraction success rate ≥95% (target 6/6 sources monthly)

**Data Quality:**
- **NFR10:** Statistical validation: ≥90% of foods have ≥3 concordant sources (variance <10%) (REQ-SCI-001)
- **NFR11:** Data freshness: all data <30 days old (monthly extraction cycle)
- **NFR12:** Conflict detection: 100% of divergences >10% automatically flagged

**API Platform:**
- **NFR13:** Zero breaking changes without explicit versioning (/api/v1 → /api/v2)
- **NFR14:** Backward compatibility guaranteed for /api/v1
- **NFR15:** Developer onboarding: first successful API call achievable in <30min
- **NFR16:** OpenAPI 3.0 spec with 100% endpoint coverage

**Security & Compliance:**
- **NFR17:** RGPD compliant (no personal data collected)
- **NFR18:** Source attribution compliance (respect licenses: Ciqual, USDA, CNF, CoFID, PFAF, Duke's)

### Additional Requirements

**From Architecture (Spring Boot + PostgreSQL + React):**
- Use Spring Boot for backend API with Spring Boot Actuator for monitoring
- Use Spring Batch for ETL pipeline with scheduling (monthly + on-demand)
- Use PostgreSQL with JSONB for flexible metadata storage
- Optimize with B-tree and GIN indexes for fast queries
- Use React for frontend with modern UI patterns
- Implement JSON-structured logging via Spring Boot Actuator
- Configure retry logic: exponential backoff, 30s max timeout per source
- Version all releases: v2026.01, v2026.02, etc.
- Daily PostgreSQL snapshots for disaster recovery

**From UX Design:**
- Responsive design for desktop and mobile (implicit)
- Intuitive dashboard with quick access to search, favorites, recipes, citations
- Visual highlighting for data divergences (colors: red for critical, orange for warnings)
- Interactive radar charts with export options (image/CSV)
- Accessible UI without paywall or usage limits for MVP beta testers
- Clear error messages for failed operations

**Starter Template Requirement:**
- No specific greenfield starter template mentioned in Architecture
- Project assumes Spring Boot + React setup from scratch

### FR Coverage Map

**Epic 1 (Data Foundation + Monitoring):** FR1, FR2, FR6, FR18, FR22, FR23, FR24, FR27
**Epic 2 (Data Quality):** FR3, FR25, FR26, FR28, FR29
**Epic 3 (Internal API):** FR4 (subset for frontend only)
**Epic 4 (Food Search):** FR7, FR13, FR16, FR17
**Epic 5 (Comparison):** FR8, FR9, FR15
**Epic 6 (Power User Features):** FR10, FR11, FR12, FR14
**Epic 7 (Public API Platform):** FR5
**Epic 8 (Advanced Admin Tools):** FR19, FR20, FR21

**Coverage Validation:** 29/29 FRs mapped ✓

## Epic List

### Epic 1: Multi-Source Data Foundation + Core Monitoring
**Goal:** Le système peut extraire, stocker, versionner les données nutritionnelles de 6 sources avec monitoring temps réel et alertes proactives.
**FRs covered:** FR1, FR2, FR6, FR18, FR22, FR23, FR24, FR27, NFR9-NFR11

### Epic 2: Data Quality & Conflict Detection Engine
**Goal:** Le système détecte automatiquement les divergences entre sources et valide statistiquement les données, garantissant la rigueur scientifique.
**FRs covered:** FR3, FR25, FR26, FR28, FR29, NFR10, NFR12

### Epic 3: Internal API for Frontend
**Goal:** Le frontend React peut consommer les données nutritionnelles via une API REST interne simple et performante.
**FRs covered:** FR4 (subset: 5 endpoints for UI only), NFR1-NFR2, NFR4

### Epic 4: Food Search & Data Transparency
**Goal:** Les utilisateurs peuvent rechercher des aliments avec autocomplétion, filtrer par source, et consulter la traçabilité complète des données (data lineage).
**FRs covered:** FR7, FR13, FR16, FR17, NFR3

### Epic 5: Multi-Food Comparison & Divergence Visualization
**Goal:** Les utilisateurs peuvent comparer jusqu'à 4 aliments côte à côte, visualiser 20+ nutriments, et identifier les divergences entre sources avec alertes visuelles.
**FRs covered:** FR8, FR9, FR15

### Epic 6: Power User Features (Recipe Calculator + Citation Generator)
**Goal:** Les utilisateurs avancés (chercheurs, nutritionnistes, passionnés) peuvent calculer des recettes personnalisées, générer des citations académiques, gérer des favoris, et exporter les données.
**FRs covered:** FR10, FR11, FR12, FR14, NFR5

### Epic 7: Public API Platform for Developers
**Goal:** Les développeurs externes peuvent intégrer healthapp dans leurs applications avec une API REST complète, documentée (OpenAPI 3.0), versionnée, et production-ready.
**FRs covered:** FR5, NFR5-NFR8, NFR13-NFR16

### Epic 8: Advanced Operations & Admin Tools
**Goal:** Les administrateurs système peuvent gérer les adapteurs sources (versioning, fallback), résoudre les conflits manuellement, et assurer la fiabilité continue.
**FRs covered:** FR19, FR20, FR21

---

## Epic 1: Multi-Source Data Foundation + Core Monitoring

### Story 1.1: Project Foundation & Database Setup

As a **System Architect**,  
I want **a Spring Boot application with PostgreSQL connection and core monitoring**,  
So that **we have a solid foundation for building the data ingestion pipeline**.

**Acceptance Criteria:**

**Given** a new Spring Boot 3.x project is initialized  
**When** the application starts  
**Then** it successfully connects to PostgreSQL database  
**And** Spring Boot Actuator endpoints are accessible at `/actuator/health` and `/actuator/metrics`  
**And** the following core tables are created:
- `foods` (id, name, source, extraction_date, metadata JSONB)
- `extraction_jobs` (id, source, status, start_time, end_time, error_log, version)

**Given** the database schema is created  
**When** a test food record is inserted  
**Then** it persists successfully with JSONB metadata support

**Test Coverage:**

**Unit Tests (5 tests):**
- `DatabaseConfigTest.shouldConnectToPostgres()` - Valide config DB
- `FoodEntityTest.shouldSerializeJsonbMetadata()` - Valide JSONB support
- `ExtractionJobEntityTest.shouldMapAllFields()` - Valide entity mapping
- `ActuatorHealthTest.shouldReturnUpStatus()` - Valide health endpoint
- `SchemaValidationTest.shouldCreateTablesWithCorrectColumns()` - Valide schema DDL

**Integration Tests (3 tests):**
- `DatabaseIntegrationTest.shouldPersistFoodWithJsonb()` - Testcontainers PostgreSQL
- `ActuatorIntegrationTest.shouldExposeMetricsEndpoint()` - Test actuator endpoints
- `FlywayMigrationTest.shouldApplySchemaSuccessfully()` - Test migrations

**Coverage Target:** ≥80% code coverage

**Technical Notes:** Spring Boot 3.x, PostgreSQL 15+, Spring Data JPA, Spring Boot Actuator

---

### Story 1.2: Spring Batch ETL Framework

As a **Data Engineer**,  
I want **a Spring Batch framework configured for ETL jobs**,  
So that **I can orchestrate multiple source extractions with proper job tracking**.

**Acceptance Criteria:**

**Given** Spring Batch dependencies are configured  
**When** a batch job is defined and executed  
**Then** job execution details are logged in `extraction_jobs` table  
**And** job can be triggered on-demand via REST endpoint `/api/admin/jobs/trigger/{jobName}`  
**And** job status can be queried via `/api/admin/jobs/status/{jobId}`

**Given** a batch job fails during execution  
**When** an error occurs  
**Then** error details are captured in `extraction_jobs.error_log`  
**And** job status is set to 'FAILED'

**Test Coverage:**

**Unit Tests (6 tests):**
- `BatchJobConfigTest.shouldDefineJobCorrectly()`
- `JobExecutionTrackerTest.shouldLogStartTime()`
- `JobExecutionTrackerTest.shouldLogEndTime()`
- `JobExecutionTrackerTest.shouldCalculateRecordsProcessed()`
- `JobTriggerControllerTest.shouldTriggerJobViaRest()`
- `JobStatusQueryTest.shouldReturnJobStatus()`

**Integration Tests (4 tests):**
- `SpringBatchIntegrationTest.shouldExecuteSimpleJob()`
- `JobRepositoryIntegrationTest.shouldPersistJobExecution()`
- `RestJobTriggerIntegrationTest.shouldTriggerJobViaApi()`
- `JobFailureIntegrationTest.shouldLogErrorOnFailure()`

**Performance Tests:**
- `JobPerformanceTest.shouldCompleteJobIn30Seconds()` - Sample 100 records

**Coverage Target:** ≥85%

**Technical Notes:** Spring Batch 5.x, job repository configuration, RESTful job orchestration

---

### Story 1.3: Ciqual-ANSES Source Adapter

As a **Data Engineer**,
I want **a Spring Batch adapter for Ciqual-ANSES database (French nutritional database)**,
So that **we can extract and normalize French food data into our unified schema**.

**Acceptance Criteria:**

**Given** the Ciqual-ANSES API is configured with authentication
**When** the monthly extraction job runs
**Then** it successfully fetches the latest Ciqual food dataset
**And** extracts minimum 3,000 foods with their nutrient values
**And** normalizes Ciqual nutrient codes to our unified nutrient taxonomy
**And** stores records in `foods` and `food_nutrients` tables with source='CIQUAL'

**Given** the extraction completes
**When** data is validated
**Then** 100% of records have valid food names, source, and extraction_date
**And** ≥95% of records have nutrient data populated
**And** extraction_jobs entry is created with metadata

**Test Coverage:**

**Unit Tests (5 tests):**
- `CiquialAdapterTest.shouldMapCiquialNutrientCodes()` - Nutrient taxonomy mapping
- `CiquialAdapterTest.shouldNormalizePortionSizes()` - Unit conversion logic
- `CiquialAdapterTest.shouldHandleInvalidNutrients()` - Data validation
- `CiquialEntityMapperTest.shouldConvertJsonToEntity()` - Entity mapping
- `CiquialAuthenticationTest.shouldAuthenticateWithApiKey()` - API auth

**Integration Tests (4 tests):**
- `CiquialAdapterIntegrationTest.shouldFetchFoodsSuccessfully()` - Mock API call
- `CiquialAdapterIntegrationTest.shouldPersistFoodsToDatabase()` - E2E with testcontainers
- `CiquialConflictPreventionTest.shouldDetectDuplicates()` - Deduplication logic
- `CiquialExtractionJobTest.shouldLogMetadataCorrectly()` - Job tracking

**Performance Tests:**
- `CiquialPerformanceTest.shouldProcessThousandRecordsIn15Seconds()` - Bulk insertion
- `CiquialMemoryTest.shouldNotExceed500MbRamDuring Extraction()` - Memory profile

**Coverage Target:** ≥85%

**Technical Notes:** Spring Batch ItemReader/Writer for Ciqual API, HTTPS + API key auth, nutrient code mapping table (reference data)

---

### Story 1.4: USDA Source Adapter

As a **Data Engineer**,
I want **a Spring Batch adapter for USDA FoodData Central database**,
So that **we can extract and normalize US food data into our unified schema**.

**Acceptance Criteria:**

**Given** the USDA FoodData Central API is configured
**When** the monthly extraction job runs
**Then** it successfully fetches USDA Foundation Foods dataset
**And** extracts minimum 7,000 foods with nutrient values
**And** normalizes USDA nutrient IDs to our unified nutrient taxonomy
**And** stores records in `foods` and `food_nutrients` tables with source='USDA'

**Given** USDA API rate limiting (120 requests/minute) is enforced
**When** extraction job runs
**Then** it respects rate limits without breaking
**And** processes all records within batch window

**Given** data quality validation
**When** extraction completes
**Then** ≥95% of records have complete nutrient profiles
**And** phytochemical data is extracted to `food_phytochemicals` table

**Test Coverage:**

**Unit Tests (6 tests):**
- `UsadAdapterTest.shouldMapFdcIdToFoodId()` - FDC ID mapping
- `UsadAdapterTest.shouldParseNutrientUnits()` - Unit standardization
- `UsadAdapterTest.shouldConvertSrLegacyToModernFormat()` - Data migration
- `UsadRateLimiterTest.shouldEnforceRateLimit()` - Rate limiting logic
- `UsadPhytochemicalExtractorTest.shouldExtractBioactiveCompounds()` - Phytochemical parsing
- `UsadExceptionHandlerTest.shouldRetryOn429Errors()` - Retry logic

**Integration Tests (4 tests):**
- `UsadAdapterIntegrationTest.shouldFetchFoundationFoodsSuccessfully()` - Mock API
- `UsadAdapterIntegrationTest.shouldPersistWithPhytochemicals()` - E2E persistence
- `UsadRateLimitIntegrationTest.shouldRespectApiLimits()` - Real rate limiting
- `UsadReconciliationTest.shouldDetectModifiedRecords()` - Incremental updates

**Performance Tests:**
- `UsadPerformanceTest.shouldProcess7000RecordsIn20Seconds()` - Bulk insertion
- `UsadNetworkTest.shouldRespectBandwidthOf50MbPerMinute()` - Network efficiency

**Coverage Target:** ≥85%

**Technical Notes:** Spring Batch with FDC API v1, rate limiting interceptor, phytochemical extraction from COMP_NUTRIENTS

---

### Story 1.5: CNF & CoFID Adapters

As a **Data Engineer**,
I want **Spring Batch adapters for Canadian CNF and CoFID databases**,
So that **we can extract and normalize Canadian nutritional data into our unified schema**.

**Acceptance Criteria:**

**Given** CNF (Canadian Nutrient File) and CoFID (Composition of Foods Integrated Dataset) are configured
**When** the monthly extraction job runs
**Then** it successfully extracts from both CNF (~5,000 foods) and CoFID (~3,000 foods)
**And** normalizes nutrient IDs from both sources to unified taxonomy
**And** stores records with source='CNF' or source='COFID' respectively

**Given** both datasets have overlapping food records
**When** data is loaded
**Then** system detects duplicates across CNF and CoFID
**And** applies deduplication strategy (preference order: CNF > CoFID > others)

**Given** extraction completes
**When** validation runs
**Then** ≥90% of records have energy values populated
**And** ≥85% have micronutrient data (vitamins, minerals)

**Test Coverage:**

**Unit Tests (7 tests):**
- `CnfAdapterTest.shouldMapCnfNutrientIds()` - CNF nutrient mapping
- `CofidAdapterTest.shouldMapCofidNutrientIds()` - CoFID nutrient mapping
- `DuplicateDetectorTest.shouldIdentifyDuplicateFoods()` - Deduplication logic
- `PreferenceStrategyTest.shouldApplySourcePreference()` - Priority ordering
- `CnfEntityMapperTest.shouldParseCanadianPortionSizes()` - Portion normalization
- `CofidEntityMapperTest.shouldHandleWildcardNutrients()` - Special field handling
- `CnfCofidConflictTest.shouldFlagHighVarianceAcrossAdapters()` - Early conflict detection

**Integration Tests (5 tests):**
- `CnfAdapterIntegrationTest.shouldExtractCnfFoodsSuccessfully()` - CNF extraction
- `CofidAdapterIntegrationTest.shouldExtractCofidFoodsSuccessfully()` - CoFID extraction
- `DeduplicationIntegrationTest.shouldResolveOverlapCorrectly()` - E2E deduplication
- `CnfCofidPersistenceTest.shouldPersistBothSourcesToDifferentRecords()` - Persistence
- `CanadianDataQualityTest.shouldValidateEnergyAndMicronutrients()` - Quality validation

**Performance Tests:**
- `CanadianAdaptersPerformanceTest.shouldProcess8000RecordsIn25Seconds()` - Combined bulk load
- `DeduplicationPerformanceTest.shouldIdentifyDuplicatesIn5Seconds()` - Dedup speed

**Coverage Target:** ≥80%

**Technical Notes:** Spring Batch CSV readers for CNF/CoFID flat files, deduplication service with fuzzy matching, source preference strategy pattern

---

### Story 1.6: Botanical Sources (PFAF & Duke's Phytochemical Database)

As a **Data Engineer**,
I want **Spring Batch adapters for PFAF (Plants for a Future) and Duke's Phytochemical Database**,
So that **we can extract botanical and bioactive compound data for specialized food categories**.

**Acceptance Criteria:**

**Given** PFAF and Duke's databases are configured
**When** the monthly extraction job runs
**Then** it successfully fetches plant botanical data from PFAF (~7,000 plant species)
**And** extracts phytochemical/bioactive compounds from Duke's database
**And** normalizes plant/botanical names to our unified schema
**And** stores records in `foods` table with source='PFAF' or source='DUKE'
**And** creates `food_phytochemicals` associations

**Given** botanical data includes phytochemicals
**When** extraction completes
**Then** each plant record has associated bioactive compounds (min 3 compounds per plant)
**And** compound properties (benefit type, potency level, references) are captured

**Given** botanical data quality validation
**When** validation runs
**Then** 100% of plant records have botanical names (scientific + common)
**And** ≥80% have medicinal use references
**And** ≥90% have phytochemical associations

**Test Coverage:**

**Unit Tests (6 tests):**
- `PfafAdapterTest.shouldMapBotanicalNamesToFoodIds()` - Botanical name mapping
- `PfafAdapterTest.shouldExtractPlantUses()` - Traditional use extraction
- `DukeAdapterTest.shouldMapPhytochemicalCompounds()` - Compound ID mapping
- `DukeAdapterTest.shouldParseBioactivityData()` - Bioactivity parsing
- `BotanicalEntityMapperTest.shouldHandleMultipleBotanicalNames()` - Name handling
- `PhytochemicalAssociationTest.shouldCreateCompoundLinks()` - Relationship mapping

**Integration Tests (4 tests):**
- `PfafAdapterIntegrationTest.shouldExtractPlantsWithUses()` - PFAF extraction
- `DukeAdapterIntegrationTest.shouldExtractPhytochemicalsSuccessfully()` - Duke's extraction
- `BotanicalFoodPersistenceTest.shouldLinkPhytochemicalsCorrectly()` - E2E persistence
- `BotanicalDataQualityTest.shouldValidateAllRequiredFields()` - Quality validation

**Performance Tests:**
- `BotanicalAdaptersPerformanceTest.shouldProcess10000PlantRecordsIn30Seconds()` - Bulk load
- `PhytochemicalIndexTest.shouldQueryCompoundsIn50MsP95()` - Query performance

**Coverage Target:** ≥80%

**Technical Notes:** Spring Batch with custom ItemReaders for PFAF/Duke's formats, botanical taxonomy mapping, phytochemical reference data model

---

### Story 1.7: Retry Logic & Error Handling

As a **Data Engineer**,
I want **a robust retry mechanism with exponential backoff for source adapter failures**,
So that **we can gracefully handle transient API failures and rate limiting without losing data**.

**Acceptance Criteria:**

**Given** a source adapter encounters a transient error (429, 500-503, timeouts)
**When** the error occurs during extraction
**Then** the system automatically retries up to 5 times
**And** applies exponential backoff: 2s, 4s, 8s, 16s, 32s (max 30s per attempt)
**And** logs retry attempts in `extraction_jobs.error_log`

**Given** a non-transient error occurs (4xx except 429, schema mismatch)
**When** the error is detected
**Then** the system fails immediately without retry
**And** captures error details with context (request body, response) for debugging

**Given** partial extraction completes (e.g., 5,000/7,000 records from USDA)
**When** extraction fails mid-batch
**Then** system creates checkpoint for resume functionality
**And** next execution can resume from last successful record
**And** logs partial success with count statistics

**Test Coverage:**

**Unit Tests (7 tests):**
- `RetryPolicyTest.shouldApplyExponentialBackoff()` - Backoff calculation
- `RetryPolicyTest.shouldStopAfter5Attempts()` - Max retry count
- `TransientErrorClassifierTest.shouldClassify429AsRetryable()` - Error classification
- `TransientErrorClassifierTest.shouldClassify400AsNonRetryable()` - Non-retryable detection
- `ErrorContextCaptureTest.shouldCaptureRequestResponse()` - Error context
- `CheckpointTest.shouldCreateResumableCheckpoint()` - Checkpoint creation
- `ErrorLogFormatterTest.shouldFormatErrorsForDebug()` - Error logging

**Integration Tests (5 tests):**
- `RetryIntegrationTest.shouldRetryAndRecoverOnTransient500()` - Mock transient failure
- `RetryIntegrationTest.shouldFailFastOnPermanent400()` - Fast fail
- `PartialExtractionTest.shouldResumeFromCheckpoint()` - Resume functionality
- `ErrorLoggingIntegrationTest.shouldCaptureContextInExtractionJob()` - E2E logging
- `RateLimitRetryTest.shouldHandle429WithCustomBackoff()` - Rate limit handling

**Performance Tests:**
- `RetryPerformanceTest.shouldNotExceedTotalTimeout30MinutesPerSource()` - Total timeout
- `ErrorRecoveryTest.shouldResumeWithoutDataLoss()` - Recovery validation

**Coverage Target:** ≥90%

**Technical Notes:** Spring Retry with ExponentialBackOffPolicy, custom RetryTemplate, error context MDC logging, checkpoint service with database persistence

---

### Story 1.8: Source Health Monitoring Dashboard

As a **System Administrator**,
I want **a real-time dashboard showing health status of all 6 data sources**,
So that **I can proactively identify and respond to data extraction failures**.

**Acceptance Criteria:**

**Given** the monitoring system is running
**When** the admin accesses `/api/admin/sources/health`
**Then** it returns JSON with status of each source:
- Source name, last extraction date, success/failure status
- Record count extracted in last 24h
- Error rate (if any failures)
- Next scheduled extraction time

**Given** a source has not been updated for >30 days
**When** the health check runs
**Then** the source is marked as STALE with warning level
**And** Slack alert is sent to #healthapp-ops channel

**Given** a source has extraction failure rate >5%
**When** the health check runs
**Then** the source is marked as UNHEALTHY
**And** critical Slack alert is sent immediately
**And** fallback strategy is evaluated (use remaining sources)

**Test Coverage:**

**Unit Tests (6 tests):**
- `HealthStatusCalculatorTest.shouldMarkSourceAsHealthy()` - Status determination
- `HealthStatusCalculatorTest.shouldMarkSourceAsStale()` - Stale detection
- `HealthStatusCalculatorTest.shouldMarkSourceAsUnhealthy()` - Unhealthy detection
- `DataFreshnessTest.shouldCalculateLastExtractionAge()` - Age calculation
- `ErrorRateCalculatorTest.shouldComputeErrorRate()` - Error rate calculation
- `NextScheduleCalculatorTest.shouldComputeNextExtractionTime()` - Schedule prediction

**Integration Tests (4 tests):**
- `HealthCheckIntegrationTest.shouldReturnStatusForAllSources()` - Full dashboard
- `StaleDetectionIntegrationTest.shouldAlertOnStaleSources()` - Stale alerts
- `UnhealthyDetectionIntegrationTest.shouldAlertOnHighFailureRate()` - Unhealthy alerts
- `SlackNotificationIntegrationTest.shouldSendAlertsToChannel()` - Slack integration

**Performance Tests:**
- `HealthCheckPerformanceTest.shouldComputeStatusIn500MsP95()` - Query performance
- `AlertingPerformanceTest.shouldSendSlackAlertsWithin2Seconds()` - Alert latency

**Coverage Target:** ≥85%

**Technical Notes:** Spring Boot actuator custom health indicators, scheduled tasks with @Scheduled, Slack webhook integration, time-series metrics tracking

---

### Story 1.9: Release Versioning & Backup Strategy

As a **Release Manager**,
I want **semantic versioning (v2026.01, v2026.02) and automated backup capability**,
So that **we can safely release updates and recover from data corruption**.

**Acceptance Criteria:**

**Given** a monthly extraction cycle completes successfully
**When** all 6 sources have been processed and validated
**Then** the system automatically creates a release version tag (v2026.02, v2026.03, etc.)
**And** records release metadata: release_version, release_date, extraction_sources (CSV), record_count_total

**Given** a release is created
**When** the release is finalized
**Then** all `extraction_jobs` entries for that cycle are tagged with release_version
**And** release notes are generated automatically: sources included, record counts, quality metrics

**Given** the backup strategy is configured
**When** daily backup runs at 02:00 UTC
**Then** PostgreSQL snapshot is created via `pg_dump`
**And** snapshot is stored in encrypted backup storage (S3 or similar)
**And** backup metadata is logged with SHA256 checksum for integrity

**Given** data corruption is detected or rollback is needed
**When** admin initiates rollback via `/api/admin/releases/rollback/{version}`
**Then** the system restores database from the backup snapshot
**And** extraction_jobs table is reset to the specified version state
**And** all data is validated post-restoration

**Test Coverage:**

**Unit Tests (6 tests):**
- `VersioningStrategyTest.shouldGenerateCorrectVersionTag()` - Version naming
- `ReleaseMetadataTest.shouldCaptureAllReleaseInfo()` - Metadata capture
- `ReleaseNotesGeneratorTest.shouldCreateHumanReadableNotes()` - Notes generation
- `BackupFilenameTest.shouldGenerateConsistentFilenames()` - Backup naming
- `ChecksumCalculatorTest.shouldComputeSha256Correctly()` - Checksum validation
- `RollbackValidatorTest.shouldVerifyRollbackCompatibility()` - Rollback validation

**Integration Tests (5 tests):**
- `VersioningIntegrationTest.shouldCreateReleaseAndTagExtractionJobs()` - E2E versioning
- `ReleaseNotesIntegrationTest.shouldGenerateAndStoreNotes()` - Notes persistence
- `BackupCreationTest.shouldCreatePostgresSnapshot()` - Backup creation
- `BackupStorageTest.shouldPersistAndRetrieveSnapshot()` - Backup storage
- `RollbackIntegrationTest.shouldRestoreFromBackupAndValidate()` - E2E rollback

**Performance Tests:**
- `BackupPerformanceTest.shouldCompleteDailyBackupIn120Seconds()` - Backup speed
- `RollbackPerformanceTest.shouldRestoreDatabaseIn180Seconds()` - Restore speed
- `ChecksumPerformanceTest.shouldComputeSha256In5Seconds()` - Checksum speed

**Coverage Target:** ≥85%

**Technical Notes:** Semantic versioning with date-based scheme, Spring task scheduling for backups, PostgreSQL pg_dump integration, S3 client for backup storage, encryption at rest

---

## Epic 2: Data Quality & Conflict Detection Engine

### Story 2.1: Automatic Conflict Detection

As a **Data Quality Engineer**,
I want **a system that automatically detects nutritional conflicts between sources when variance >10%**,
So that **we can flag divergences for investigation and provide confidence metrics to users**.

**Acceptance Criteria:**

**Given** food records from multiple sources are aggregated
**When** nutritional value variance is calculated
**Then** system identifies conflicts when variance >10% between any two sources
**And** creates conflict records in `conflicts` table with source pairs and variance %
**And** marks conflicting records for manual review

**Given** a conflict is detected
**When** the conflict resolution dashboard is accessed
**Then** administrators can view the conflicting values from all sources
**And** apply manual corrections or choose preferred source
**And** resolution is logged with reasoning

[Detailed ACs to be elaborated before Sprint 3]

**Test Coverage:** ≥80%

**Technical Notes:** Variance calculation service, conflict detection algorithm, statistical validation

---

### Story 2.2: Statistical Validation Metrics

As a **Data Scientist**,
I want **to calculate statistical metrics (mean, median, std deviation) for multi-source aggregation**,
So that **we can validate data quality and provide confidence intervals to users**.

**Acceptance Criteria:**

**Given** nutrient values from multiple sources exist
**When** aggregation runs
**Then** system calculates: mean, median, standard deviation, 95% confidence interval
**And** stores these metrics in `food_nutrients` table as JSONB metadata
**And** outliers (>3σ from mean) are flagged for review

[Detailed ACs to be elaborated before Sprint 3]

**Test Coverage:** ≥80%

**Technical Notes:** Statistical calculations (numpy-like in Java), outlier detection algorithm, confidence interval computation

---

### Story 2.3: Data Quality Report Generation

As a **Operations Manager**,
I want **monthly quality reports showing extraction stats, conflict metrics, and data freshness**,
So that **we can track data quality trends and identify systematic issues**.

**Acceptance Criteria:**

**Given** a monthly extraction cycle completes
**When** the quality report generation runs
**Then** report includes: total records extracted, extraction success rate per source, conflict count/rate, stale data count
**And** report is generated as HTML/PDF with visualizations
**And** report is emailed to ops team and stored in report archive

[Detailed ACs to be elaborated before Sprint 3]

**Test Coverage:** ≥75%

**Technical Notes:** Report generation service, visualization library (Chart.js or similar), email integration

---

## Epic 3: Internal API for Frontend

### Story 3.1: Food Search Endpoint

As a **Frontend Developer**,
I want **a GET /api/v1/foods endpoint with search, filtering, and pagination**,
So that **the React frontend can populate the food search interface**.

**Acceptance Criteria:**

**Given** a frontend search request is made
**When** GET /api/v1/foods?query=apple&source=USDA&limit=20&offset=0 is called
**Then** API returns paginated results with food name, ID, all available sources
**And** response time is <500ms P95
**And** Redis cache hit rate ≥70% for frequent searches

[Detailed ACs to be elaborated before Sprint 3]

**Test Coverage:** ≥85%

**Technical Notes:** Spring REST controller, JPA queries with pagination, Redis caching strategy

---

### Story 3.2: Food Comparison Endpoint

As a **Frontend Developer**,
I want **a POST /api/v1/foods/compare endpoint for side-by-side comparison**,
So that **the React frontend can display multi-food comparison views**.

**Acceptance Criteria:**

**Given** a comparison request with 2-4 food IDs is made
**When** POST /api/v1/foods/compare is called with food_ids array
**Then** API returns unified nutrient values for all selected foods
**And** includes statistical metrics (mean, std dev, confidence intervals)
**And** flags conflicts where variance >10%
**And** response time <500ms P95

[Detailed ACs to be elaborated before Sprint 3]

**Test Coverage:** ≥85%

**Technical Notes:** POST endpoint design, multi-source aggregation logic, performance optimization

---

### Story 3.3: Conflict & Phytochemical Endpoints

As a **Frontend Developer**,
I want **GET /api/v1/conflicts and GET /api/v1/phytochemicals endpoints**,
So that **the React frontend can display conflict details and bioactive compound information**.

**Acceptance Criteria:**

**Given** conflict details are requested
**When** GET /api/v1/conflicts?food_id=123 is called
**Then** API returns conflict records with source pairs, variance %, and resolution status
**And** supports filtering by severity level
**And** response time <300ms P95

**Given** phytochemical search is requested
**When** GET /api/v1/phytochemicals?query=quercetin is called
**Then** API returns bioactive compounds with food sources and benefit types
**And** supports pagination and filtering
**And** response time <300ms P95

[Detailed ACs to be elaborated before Sprint 3]

**Test Coverage:** ≥80%

**Technical Notes:** Query optimization, filtering pipeline, response serialization

---

## Epic 4: Food Search & Data Transparency

### Story 4.1: Search Interface with Autocomplete

As a **End User**,
I want **a search box with autocomplete suggestions and source filtering**,
So that **I can quickly find foods and view their nutritional data by source**.

**Acceptance Criteria:**

**Given** I type in the search box
**When** I enter ≥2 characters
**Then** autocomplete shows up to 10 suggestions matching my query
**And** suggestions are ranked by relevance (exact match > prefix match > fuzzy)
**And** each suggestion displays food name and available sources as badges

**Given** I want to filter by specific sources
**When** I select source filter (USDA, CIQUAL, etc.)
**Then** search results are filtered to show only foods from selected sources
**And** filters persist during my session

[Detailed ACs to be elaborated before Sprint 4]

**Test Coverage:** ≥80%

**Technical Notes:** Frontend autocomplete component, frontend-side filtering, debouncing for API calls

---

### Story 4.2: Data Lineage Display

As a **Researcher**,
I want **to see complete data lineage for each nutrient: source, methodology, extraction date, confidence score**,
So that **I can assess data credibility and cite sources properly**.

**Acceptance Criteria:**

**Given** I view a food's nutritional profile
**When** I click on a nutrient value
**Then** a detailed lineage panel shows: source name, extraction date, measurement methodology, confidence score (95% CI)
**And** lineage includes data quality metrics (outlier status, variance from mean)
**And** I can export this metadata in JSON or CSV format

[Detailed ACs to be elaborated before Sprint 4]

**Test Coverage:** ≥75%

**Technical Notes:** Data lineage UI component, metadata extraction from backend, export functionality

---

### Story 4.3: Phytochemical Search & Plant Database

As a **Power User (Researcher/Nutritionist)**,
I want **to search phytochemicals and bioactive compounds from Duke's database**,
So that **I can discover health benefits of specific plants and herbs**.

**Acceptance Criteria:**

**Given** I access the phytochemical search feature
**When** I search for a compound (e.g., "quercetin", "anthocyanins")
**Then** results show foods/plants containing that compound
**And** display compound benefits, dosage recommendations, and scientific references
**And** I can filter by plant type (herbs, spices, fruits)

[Detailed ACs to be elaborated before Sprint 4]

**Test Coverage:** ≥75%

**Technical Notes:** Phytochemical search UI, compound benefit display, reference linking

---

## Epic 5: Multi-Food Comparison & Divergence Visualization

### Story 5.1: Side-by-Side Comparison Interface

As a **End User**,
I want **to compare nutritional profiles of up to 4 foods side-by-side**,
So that **I can make informed dietary decisions**.

**Acceptance Criteria:**

**Given** I select 2-4 foods for comparison
**When** I view the comparison page
**Then** a table displays 20+ nutrients for all selected foods
**And** nutrients are normalized to same units (per 100g)
**And** I can toggle between different views: table, chart (bar/radar)
**And** page loads in <2s P95

[Detailed ACs to be elaborated before Sprint 5]

**Test Coverage:** ≥80%

**Technical Notes:** Comparison view component, multi-axis visualization, performance optimization

---

### Story 5.2: Divergence Visualization & Alerting

As a **End User**,
I want **to see visual alerts when nutrient values diverge >10% between sources**,
So that **I understand data uncertainty and reliability**.

**Acceptance Criteria:**

**Given** I view a comparison with multi-source data
**When** variance >10% is detected between sources
**Then** divergent cells are color-coded: RED for >20% variance, ORANGE for 10-20% variance
**And** a tooltip shows source-by-source breakdown and variance %
**And** conflicting sources are highlighted with explanatory notes

[Detailed ACs to be elaborated before Sprint 5]

**Test Coverage:** ≥75%

**Technical Notes:** Conditional cell coloring logic, tooltip implementation, variance computation

---

### Story 5.3: Interactive Radar Charts

As a **Power User**,
I want **interactive radar charts showing multi-dimensional nutrient profiles**,
So that **I can visually compare nutrient completeness across foods**.

**Acceptance Criteria:**

**Given** I view a food's nutrient profile
**When** I select "Radar Chart" visualization
**Then** chart displays key nutrients (protein, carbs, fats, vitamins, minerals) as axes
**And** I can compare up to 3 foods on the same chart
**And** I can export chart as PNG or PDF
**And** chart is interactive (zoom, hover for values)

[Detailed ACs to be elaborated before Sprint 5]

**Test Coverage:** ≥75%

**Technical Notes:** Radar chart library (Chart.js or D3.js), chart export functionality

---

## Epic 6: Power User Features (Recipe Calculator + Citation Generator)

### Story 6.1: Recipe Calculator

As a **Nutritionist / Health Enthusiast**,
I want **to calculate total nutritional content of custom recipes**,
So that **I can track nutritional intake and provide client recommendations**.

**Acceptance Criteria:**

**Given** I create a new recipe
**When** I add ingredients with quantities (grams, cups, etc.)
**Then** system automatically calculates total macros and micros
**And** displays nutritional breakdown as table and pie chart
**And** I can save recipe and retrieve it later
**And** calculation is <2s for 20+ ingredient recipe

[Detailed ACs to be elaborated before Sprint 6]

**Test Coverage:** ≥85%

**Technical Notes:** Recipe model, portion conversion service, aggregation logic

---

### Story 6.2: Academic Citation Generator

As a **Researcher**,
I want **to generate academic citations (APA, IEEE, Vancouver) for food data**,
So that **I can cite nutritional sources in research papers**.

**Acceptance Criteria:**

**Given** I view a food's nutritional profile
**When** I click "Generate Citation"
**Then** system generates citations in multiple formats (APA, IEEE, Vancouver)
**And** citation includes: food name, source database, extraction date, data lineage
**And** citation can be copied to clipboard or exported as BibTeX
**And** I can customize citation fields before generation

[Detailed ACs to be elaborated before Sprint 6]

**Test Coverage:** ≥80%

**Technical Notes:** Citation templates, metadata extraction, export formats

---

### Story 6.3: Data Export & Favorites Management

As a **Power User**,
I want **to export comparison data to CSV/PDF and manage favorite foods**,
So that **I can create reports and reuse frequently accessed data**.

**Acceptance Criteria:**

**Given** I view a comparison or recipe
**When** I click "Export"
**Then** system generates CSV or PDF with all displayed data
**And** PDF includes charts and lineage metadata
**And** export completes in <5s for 1,000 foods

**Given** I want to save favorite foods
**When** I click the heart icon on a food
**Then** food is added to "Favorites" list (persisted in browser local storage)
**And** I can access favorites from quick menu

[Detailed ACs to be elaborated before Sprint 6]

**Test Coverage:** ≥75%

**Technical Notes:** Export service (iText/Apache POI), CSV generation, favorites persistence

---

## Epic 7: Public API Platform for Developers

### Story 7.1: Public REST API with OpenAPI Documentation

As a **External Developer**,
I want **comprehensive REST API documentation (OpenAPI 3.0) with code examples**,
So that **I can integrate healthapp data into my applications**.

**Acceptance Criteria:**

**Given** I visit the API documentation portal
**When** I access /api/docs (Swagger UI)
**Then** I see all endpoints with request/response schemas
**And** each endpoint has working code examples in JavaScript, Python, cURL
**And** documentation includes authentication, rate limits, and error codes
**And** I can execute test requests directly from the UI (try-it-out)

[Detailed ACs to be elaborated before Sprint 7]

**Test Coverage:** ≥80%

**Technical Notes:** Springdoc-openapi integration, Swagger UI configuration, code example generation

---

### Story 7.2: API Versioning & Backward Compatibility

As a **Platform Owner**,
I want **zero breaking changes and explicit versioning (/api/v1 → /api/v2)**,
So that **external developers can rely on stable API contracts**.

**Acceptance Criteria:**

**Given** the API evolves
**When** breaking changes are needed
**Then** new version (/api/v2) is released alongside /api/v1
**And** /api/v1 is maintained for ≥12 months with security patches
**And** migration guides are provided for developers
**And** deprecation notices are published 3 months in advance

[Detailed ACs to be elaborated before Sprint 7]

**Test Coverage:** ≥75%

**Technical Notes:** API versioning strategy, controller versioning, deprecation headers

---

### Story 7.3: API Monitoring & Rate Limiting

As a **Platform Owner**,
I want **rate limiting, monitoring, and developer onboarding features**,
So that **the API remains reliable and developers can quickly integrate**.

**Acceptance Criteria:**

**Given** an external developer is using the API
**When** they make API calls
**Then** rate limits are enforced: 100 req/min per API key
**And** 429 (Too Many Requests) responses include Retry-After header
**And** API metrics (latency, error rate) are logged for monitoring
**And** first successful API call is achievable in <30 min (per NFR15)

[Detailed ACs to be elaborated before Sprint 7]

**Test Coverage:** ≥80%

**Technical Notes:** Rate limiting interceptor, metrics collection, onboarding documentation

---

## Epic 8: Advanced Operations & Admin Tools

### Story 8.1: Adapter Management & Versioning

As a **System Administrator**,
I want **to manage source adapters with version control and fallback strategies**,
So that **we can gradually migrate adapters and maintain service reliability**.

**Acceptance Criteria:**

**Given** a new adapter version is released
**When** it's deployed
**Then** the system can run both current + legacy adapter versions simultaneously
**And** traffic can be gradually shifted from legacy to new version (blue-green deployment)
**And** quick rollback to previous adapter version is possible without data loss

[Detailed ACs to be elaborated before Sprint 8]

**Test Coverage:** ≥80%

**Technical Notes:** Adapter versioning strategy, blue-green deployment, feature flags

---

### Story 8.2: Conflict Resolution Dashboard

As a **Data Quality Manager**,
I want **an admin dashboard for investigating and manually resolving conflicts**,
So that **I can ensure data accuracy and implement fallback strategies**.

**Acceptance Criteria:**

**Given** conflicts are detected
**When** I access /api/admin/conflicts dashboard
**Then** I see all unresolved conflicts with source pairs, variance %, and affected food count
**And** I can review source-by-source values and select the authoritative source
**And** resolution is logged with timestamp, resolver name, and reasoning
**And** resolved conflicts update the unified data for end users

[Detailed ACs to be elaborated before Sprint 8]

**Test Coverage:** ≥80%

**Technical Notes:** Admin dashboard UI, conflict review workflow, resolution logging

---

### Story 8.3: Fallback Strategy & Source Prioritization

As a **System Architect**,
I want **to implement fallback priority strategies ensuring minimum 4/6 sources**,
So that **we can serve users even if 2 sources fail**.

**Acceptance Criteria:**

**Given** one or more sources fail
**When** the extraction runs
**Then** system applies fallback strategy: use Ciqual + USDA as baseline, supplement with CNF/CoFID/PFAF/Duke's
**And** if <4 sources available, extract partially and flag data as "partial" in metadata
**And** users are informed of data freshness status
**And** fallback logic is auditable (logged in extraction_jobs)

[Detailed ACs to be elaborated before Sprint 8]

**Test Coverage:** ≥80%

**Technical Notes:** Fallback strategy service, source availability checking, data freshness flagging

---

