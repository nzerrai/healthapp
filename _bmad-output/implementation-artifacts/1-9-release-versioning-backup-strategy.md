# Story 1.9: Release Versioning & Backup Strategy

Status: ready-for-dev

## Story

As a **DevOps Engineer**,
I want **automated versioning, release notes generation, and backup strategy for data extractions**,
So that **we can safely roll back to previous versions if needed**.

## Acceptance Criteria

### AC#1: Semantic Versioning Implementation
**Given** application releases are deployed
**When** version is incremented
**Then** semantic versioning is used (MAJOR.MINOR.PATCH)
**And** version is automatically incremented based on changes
**And** version is accessible via API endpoint (/api/v1/version)
**And** version is logged on application startup

### AC#2: Automated Changelog Generation
**Given** commits follow conventional commits format (feat:, fix:, break:)
**When** release is prepared
**Then** CHANGELOG.md is automatically generated from git commits
**And** grouped by type (Features, Fixes, Breaking Changes)
**And** links to GitHub issues are included
**And** contributors are listed

### AC#3: Data Extraction Versioning
**Given** data extraction completes
**When** data is persisted
**Then** extraction is tagged with version
**And** extraction_date is recorded with version number
**And** metadata includes: extraction_date, version, source, record_count, data_hash
**And** data snapshots are searchable by version

### AC#4: Database Backup Strategy
**Given** production database is active
**When** backup schedule runs
**Then** daily incremental backups are created (11 PM UTC)
**And** weekly full backups are created (Sunday 1 AM UTC)
**And** backup retention policy: 30 days for incremental, 90 days for full
**And** backups are stored in encrypted format
**And** backup location is configurable (S3, GCS, local)

### AC#5: Backup Verification & Recovery
**Given** backups are created
**When** verification schedule runs (daily at 2 AM UTC)
**Then** backup integrity is verified (restore test)
**And** metrics show success/failure rate
**And** recovery procedures are documented
**And** recovery time is < 1 hour for full restore

### AC#6: Rollback Procedures
**Given** production issues are detected
**When** rollback is requested
**Then** database can be restored from backup
**And** data extraction version can be reverted
**And** application version can be downgraded
**And** all changes are audited and logged

## Tasks / Subtasks

### Task 1: Semantic Versioning Setup
- [ ] 1.1 Create VersionService component
- [ ] 1.2 Define version format and storage (pom.xml + runtime)
- [ ] 1.3 Create version increment logic
- [ ] 1.4 Add @RestController endpoint for version
- [ ] 1.5 Implement version logging on startup

### Task 2: Changelog Generation
- [ ] 2.1 Create ChangelogGenerator service
- [ ] 2.2 Implement conventional commits parser
- [ ] 2.3 Group commits by type (feat, fix, break)
- [ ] 2.4 Generate markdown format CHANGELOG.md
- [ ] 2.5 Add GitHub issue linking

### Task 3: Data Extraction Versioning
- [ ] 3.1 Add version field to food/nutrient entities
- [ ] 3.2 Create extraction_metadata table
- [ ] 3.3 Store metadata on extraction completion
- [ ] 3.4 Add data hash calculation (SHA256)
- [ ] 3.5 Create API endpoint to query by version

### Task 4: Backup Infrastructure
- [ ] 4.1 Create BackupService component
- [ ] 4.2 Implement Quartz scheduler for backups
- [ ] 4.3 Create S3 backup writer (AWS SDK)
- [ ] 4.4 Create GCS backup writer (Google Cloud SDK)
- [ ] 4.5 Create local filesystem backup writer
- [ ] 4.6 Implement encryption (AES-256)

### Task 5: Backup Scheduling & Retention
- [ ] 5.1 Configure daily incremental backup (11 PM UTC)
- [ ] 5.2 Configure weekly full backup (Sunday 1 AM UTC)
- [ ] 5.3 Implement retention policy (30d incremental, 90d full)
- [ ] 5.4 Create cleanup job for expired backups
- [ ] 5.5 Add backup rotation logic

### Task 6: Backup Verification
- [ ] 6.1 Create BackupVerificationService
- [ ] 6.2 Implement restore test (to temporary database)
- [ ] 6.3 Compare restored data with original
- [ ] 6.4 Log verification results
- [ ] 6.5 Alert on verification failures

### Task 7: Recovery Procedures
- [ ] 7.1 Create RestoreService component
- [ ] 7.2 Implement restore from backup procedure
- [ ] 7.3 Create data extraction rollback logic
- [ ] 7.4 Create application version rollback logic
- [ ] 7.5 Audit all restore operations

### Task 8: Admin API Endpoints
- [ ] 8.1 GET /api/admin/version - Current version
- [ ] 8.2 GET /api/admin/changelog - Version history
- [ ] 8.3 GET /api/admin/backups - List available backups
- [ ] 8.4 GET /api/admin/backups/{id}/verify - Verify backup
- [ ] 8.5 POST /api/admin/restore/{backup-id} - Restore from backup
- [ ] 8.6 GET /api/admin/audit-log - Restore operations audit

### Task 9: Configuration Management
- [ ] 9.1 Add backup configuration to application.yml
- [ ] 9.2 Create BackupConfiguration @ConfigurationProperties
- [ ] 9.3 Add cloud provider credentials (S3/GCS)
- [ ] 9.4 Create backup strategy selector (which cloud provider)
- [ ] 9.5 Add environment-specific backup policies

### Task 10: Unit & Integration Tests (≥85%)
- [ ] 10.1 Test version incrementation logic
- [ ] 10.2 Test changelog generation from commits
- [ ] 10.3 Test backup creation and encryption
- [ ] 10.4 Test backup verification (restore test)
- [ ] 10.5 Test backup rotation and retention
- [ ] 10.6 Test recovery and rollback procedures
- [ ] 10.7 Test admin API endpoints
- [ ] 10.8 Test audit logging

### Task 11: Documentation & Deployment
- [ ] 11.1 Create versioning strategy guide
- [ ] 11.2 Create backup & recovery runbook
- [ ] 11.3 Create rollback procedures guide
- [ ] 11.4 Document admin API endpoints
- [ ] 11.5 Create CloudFormation/Terraform for backup infrastructure

## Dev Notes

### Technical Decisions

**Version Storage:**
- pom.xml <version> is source of truth
- RuntimeProperties exposes version at runtime
- Git tags created for releases

**Changelog Generation:**
- Parse git log with conventional commits format
- Automatic on release (pre-commit hook or CI/CD)
- Manual generation supported (Maven plugin)

**Backup Storage:**
- Cloud storage preferred (S3/GCS) for durability
- Local filesystem as fallback for development
- Encryption at rest (AES-256)
- Retention policy per environment

**Restore Strategy:**
- Test restore to temporary database (not production)
- Verify data integrity (row counts, checksums)
- Document RTO/RPO targets
- Regular restore drills (quarterly)

### Architecture

```
VersionService
├── Version tracking (MAJOR.MINOR.PATCH)
├── Changelog generation
└── Version API endpoint

BackupService
├── BackupScheduler (Quartz)
├── BackupWriter (S3/GCS/Local)
├── BackupVerifier (restore test)
├── BackupRetention (cleanup)
└── BackupRegistry (metadata)

RestoreService
├── RestoreManager (orchestration)
├── DataRestorer (database operations)
├── ExtractionRollback (version revert)
└── AuditLogger (operations log)
```

### Configuration Example

```yaml
backup:
  enabled: true
  strategy: s3  # s3, gcs, local
  schedule:
    incremental: "0 0 23 * * ?"  # Daily 11 PM
    full: "0 0 1 ? * 0"          # Weekly Sunday 1 AM
  retention:
    incremental-days: 30
    full-days: 90
  s3:
    bucket: healthapp-backups
    region: us-east-1
    encryption: AES256
  verification:
    enabled: true
    schedule: "0 0 2 * * ?"      # Daily 2 AM

versioning:
  enabled: true
  strategy: semantic              # semantic, date-based
  changelog:
    auto-generate: true
    commit-format: conventional    # conventional, angular
```

## Testing Standards

**Coverage Target:** ≥85%

**Test Scenarios:**
- Version increment on release
- Changelog generation from commits
- Backup creation (various providers)
- Backup encryption/decryption
- Backup verification (restore test)
- Data integrity after restore
- Backup retention/rotation
- Rollback to previous version
- Audit logging for all operations
- API endpoint functionality
- Configuration loading

**Performance Tests:**
- Full backup time < 30 minutes (for 1M records)
- Restore time < 1 hour
- Verification time < 15 minutes
- Backup encryption overhead < 10%

## File List

**To Create (15 files):**
- domain/model/Version.java (domain model)
- domain/port/outbound/VersionRepository.java
- domain/port/outbound/BackupRepository.java
- domain/service/VersionService.java
- domain/service/RollbackService.java
- adapter/outbound/version/VersionServiceImpl.java
- adapter/outbound/backup/BackupScheduler.java
- adapter/outbound/backup/BackupWriter.java
- adapter/outbound/backup/S3BackupWriter.java
- adapter/outbound/backup/GcsBackupWriter.java
- adapter/outbound/backup/BackupVerifier.java
- adapter/outbound/backup/RestoreManager.java
- adapter/inbound/rest/AdminVersionController.java
- adapter/inbound/rest/AdminBackupController.java
- migration/V1_9__create_versioning_tables.sql

**To Modify (3 files):**
- pom.xml (add version property)
- application.yml (backup configuration)
- FoodEntity.java (add version field)

**Tests (8 files):**
- test/java/com/healthapp/domain/service/VersionServiceTest.java
- test/java/com/healthapp/adapter/outbound/backup/BackupWriterTest.java
- test/java/com/healthapp/adapter/outbound/backup/BackupVerifierTest.java
- test/java/com/healthapp/adapter/outbound/backup/RestoreManagerTest.java
- test/java/com/healthapp/adapter/inbound/rest/AdminVersionControllerTest.java
- test/java/com/healthapp/adapter/inbound/rest/AdminBackupControllerTest.java
- test/java/com/healthapp/integration/BackupRecoveryIntegrationTest.java
- test/java/com/healthapp/integration/RollbackIntegrationTest.java

## Implementation Sequence

**Phase 1: Versioning (Day 1)**
- Semantic versioning setup
- Changelog generation
- Version API endpoint

**Phase 2: Backup Infrastructure (Day 1-2)**
- Backup scheduling
- Multi-provider support (S3/GCS/Local)
- Encryption implementation

**Phase 3: Verification & Recovery (Day 2-3)**
- Backup verification
- Restore procedures
- Rollback automation

**Phase 4: Admin & Documentation (Day 3)**
- Admin API endpoints
- Configuration management
- Documentation and runbooks

---

**Story Status:** ready-for-dev
**Estimated Effort:** 2-3 days
**Created:** 2026-02-11
**Ready For:** Implementation planning
