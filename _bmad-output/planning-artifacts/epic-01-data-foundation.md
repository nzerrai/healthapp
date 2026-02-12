---
epicNumber: 1
epicTitle: 'Multi-Source Data Foundation + Core Monitoring'
projectName: 'healthapp'
sprintTarget: 'Sprint 1'
status: 'READY_FOR_DEVELOPMENT'
storiesCount: 9
estimatedTests: 130
createdDate: '2026-02-07'
---

# Epic 1: Multi-Source Data Foundation + Core Monitoring

## Epic Goal

Le système peut extraire, stocker, versionner les données nutritionnelles de 6 sources avec monitoring temps réel et alertes proactives.

## Requirements Covered

**Functional Requirements:** FR1, FR2, FR6, FR18, FR22, FR23, FR24, FR27

**Non-Functional Requirements:** NFR9, NFR10, NFR11

## Stories Overview

| Story | Title | Tests | Coverage |
|-------|-------|-------|----------|
| 1.1 | Project Foundation & Database Setup | 8 | ≥80% |
| 1.2 | Spring Batch ETL Framework | 11 | ≥85% |
| 1.3 | Ciqual-ANSES Source Adapter | 11 | ≥85% |
| 1.4 | USDA Source Adapter | 12 | ≥85% |
| 1.5 | CNF & CoFID Adapters | 14 | ≥80% |
| 1.6 | Botanical Sources (PFAF & Duke's) | 12 | ≥80% |
| 1.7 | Retry Logic & Error Handling | 14 | ≥90% |
| 1.8 | Source Health Monitoring Dashboard | 12 | ≥85% |
| 1.9 | Release Versioning & Backup Strategy | 14 | ≥85% |

**Total Tests:** ~130 (79 unit, 33 integration, 7 performance, 10 E2E/chaos)

---

## Story 1.1: Project Foundation & Database Setup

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

## Story 1.2: Spring Batch ETL Framework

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

## Story 1.3: Ciqual-ANSES Source Adapter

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

## Story 1.4: USDA Source Adapter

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

## Story 1.5: CNF & CoFID Adapters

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

## Story 1.6: Botanical Sources (PFAF & Duke's Phytochemical Database)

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

## Story 1.7: Retry Logic & Error Handling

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

## Story 1.8: Source Health Monitoring Dashboard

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

## Story 1.9: Release Versioning & Backup Strategy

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

## Epic 1 Summary

**Total Stories:** 9
**Total Estimated Tests:** ~130 tests
- **Unit Tests:** 79
- **Integration Tests:** 33
- **Performance Tests:** 7
- **E2E/Chaos Tests:** 10

**Tech Stack:**
- Spring Boot 3.x
- Spring Batch 5.x
- PostgreSQL 15+
- Spring Boot Actuator
- Spring Retry
- Testcontainers
- Slack Webhooks

**Sprint 1 Readiness:** ✅ READY FOR DEVELOPMENT

**Next Steps:**
1. Initialize Spring Boot project
2. Configure PostgreSQL database
3. Implement stories sequentially (1.1 → 1.9)
4. Run test suite after each story completion
5. Deploy to staging environment for validation
