# Story 1.2: Spring Batch ETL Framework

Status: done

## Story

En tant que **Data Engineer**,
Je veux **un framework Spring Batch configuré pour les jobs ETL**,
Afin que **je puisse orchestrer plusieurs extractions de sources avec un tracking approprié des jobs**.

## Contexte

Cette story construit sur les fondations établies par les Stories 1.1 et 1.1-bis :
- **Story 1.1** : Base de données PostgreSQL avec tables `foods` et `extraction_jobs`
- **Story 1.1-bis** : Architecture hexagonale avec domaine pur, ports et adaptateurs

L'objectif de cette story est d'ajouter la couche Spring Batch pour orchestrer les jobs d'extraction de données, tout en respectant strictement l'architecture hexagonale établie.

## Acceptance Criteria

### AC1: Configuration Spring Batch

**Given** Spring Batch 5.x est configuré
**When** l'application démarre
**Then** :
- Job Repository est initialisé (JDBC-based pour production)
- JobLauncher est disponible pour exécution de jobs
- Tables Spring Batch métadonnées sont créées (`BATCH_JOB_*`)
- La configuration respecte l'architecture hexagonale (pas de dépendances domain → Spring Batch)

### AC2: REST API - Déclenchement de Job

**Given** un job batch est défini
**When** un administrateur appelle `POST /api/admin/jobs/trigger/{jobName}`
**Then** :
- Le job est déclenché avec succès
- Une réponse HTTP 202 (Accepted) est retournée avec `jobId`, `jobName`, `startTime`, `status`
- Les détails d'exécution sont loggés dans la table `extraction_jobs`
- Si le job n'existe pas, retourner HTTP 400 (Bad Request)

### AC3: REST API - Status de Job

**Given** un job a été exécuté
**When** un administrateur appelle `GET /api/admin/jobs/status/{jobId}`
**Then** :
- Le status actuel du job est retourné : UNKNOWN, STARTED, COMPLETED, STOPPED, FAILED
- La réponse inclut : `jobId`, `jobName`, `status`, `startTime`, `endTime`, `recordsProcessed`
- Les métriques de temps d'exécution sont calculées
- HTTP 200 (OK) avec les données si le job existe, sinon HTTP 404 (Not Found)

### AC4: Tracking d'Exécution dans `extraction_jobs`

**Given** un job batch s'exécute
**When** le job démarre
**Then** :
- Un enregistrement est créé dans `extraction_jobs` avec `status='RUNNING'`
- Le `start_time` est enregistré (UTC)
- Le `source` est spécifié (ex: 'CIQUAL', 'USDA', etc.)

**When** le job se termine avec succès
**Then** :
- Le status est mis à jour à `'COMPLETED'`
- Le `end_time` est enregistré
- Le `records_processed` contient le nombre de records traités
- Le `execution_time_ms` est calculé et stocké

**When** le job échoue
**Then** :
- Le status est mis à jour à `'FAILED'`
- Le `error_log` contient la stack trace complète et le contexte d'erreur
- Le `end_time` est enregistré

### AC5: Tous les Tests Passent

**Given** le code est implémenté
**When** la suite de tests est exécutée
**Then** :
- **6 unit tests** passent (sans contexte Spring)
- **4 integration tests** passent (avec Testcontainers PostgreSQL)
- **1 performance test** passe : traiter 100 records en <30 secondes
- Coverage code ≥85%
- Tests ArchUnit passent (validation architecture hexagonale)

## Tasks / Subtasks

### Phase 1: Configuration Spring Batch

- [ ] Task 1: Ajouter dépendances Spring Batch (AC: #1)
  - [ ] Ajouter `spring-boot-starter-batch` au pom.xml
  - [ ] Ajouter `spring-retry` et `aspectjweaver` (pour retry capability)
  - [ ] Vérifier versions compatibles avec Spring Boot 3.2.2

- [ ] Task 2: Configuration Spring Batch (AC: #1)
  - [ ] Créer `config/BatchConfiguration.java` avec `@EnableBatchProcessing`
  - [ ] Configurer JDBC JobRepository (utilise DataSource existant)
  - [ ] Définir un sample job bean pour tests

- [ ] Task 3: Migration Flyway pour tables Spring Batch (AC: #1)
  - [ ] Créer migration Flyway `V3__create_spring_batch_tables.sql`
  - [ ] Inclure tables : `BATCH_JOB_INSTANCE`, `BATCH_JOB_EXECUTION`, `BATCH_STEP_EXECUTION`, `BATCH_JOB_EXECUTION_CONTEXT`
  - [ ] Tester migration avec Flyway

### Phase 2: Adapter Layer - REST API

- [ ] Task 4: Job Trigger Controller (AC: #2)
  - [ ] Créer `adapter/inbound/rest/JobTriggerController.java`
  - [ ] Endpoint `POST /api/admin/jobs/trigger/{jobName}`
  - [ ] Mapper la réponse vers `JobExecutionResponse` DTO
  - [ ] Gérer erreurs : job non trouvé (400), erreur exécution (500)

- [ ] Task 5: Job Status Controller (AC: #3)
  - [ ] Créer `adapter/inbound/rest/JobStatusController.java`
  - [ ] Endpoint `GET /api/admin/jobs/status/{jobId}`
  - [ ] Mapper la réponse vers `JobStatusResponse` DTO
  - [ ] Inclure métriques : `recordsProcessed`, `executionTimeMs`

- [ ] Task 6: DTOs et Mappers (AC: #2, #3)
  - [ ] Créer `adapter/inbound/rest/dto/JobExecutionResponse.java`
  - [ ] Créer `adapter/inbound/rest/dto/JobStatusResponse.java`
  - [ ] Créer mappers pour conversion domain ↔ DTO

### Phase 3: Adapter Layer - Spring Batch Listeners

- [ ] Task 7: Job Execution Listener (AC: #4)
  - [ ] Créer `adapter/inbound/batch/listener/JobExecutionListener.java`
  - [ ] Implémenter `beforeJob()` : créer enregistrement dans `extraction_jobs` avec status=RUNNING
  - [ ] Implémenter `afterJob()` : mettre à jour status=COMPLETED/FAILED, enregistrer end_time

- [ ] Task 8: Intégration avec ExtractionJobRepository (AC: #4)
  - [ ] Utiliser `ExtractionJobRepository` port (domain/port/outbound)
  - [ ] Mapper `JobExecution` (Spring Batch) → `ExtractionJob` (domain model)
  - [ ] Enregistrer stack trace dans `error_log` en cas d'échec

### Phase 4: Domain Use Case (Si Nécessaire)

- [ ] Task 9: Créer DataIngestionUseCase interface (AC: #1)
  - [ ] Créer `domain/port/inbound/DataIngestionUseCase.java` (interface pure Java)
  - [ ] Définir méthodes : `triggerIngestion(String source)`, `getJobStatus(Long jobId)`
  - [ ] AUCUNE dépendance Spring ou Spring Batch dans domain/

- [ ] Task 10: Implémenter use case dans adapter layer (AC: #1)
  - [ ] Créer `adapter/inbound/batch/DataIngestionJobService.java`
  - [ ] Implémenter l'interface `DataIngestionUseCase`
  - [ ] Utiliser JobLauncher (Spring Batch) en interne

### Phase 5: Tests Unitaires (6 tests)

- [ ] Task 11: Tests de configuration Batch (AC: #5)
  - [ ] Test: `BatchJobConfigTest.shouldDefineJobCorrectly()`
  - [ ] Vérifier que job bean est créé sans erreur

- [ ] Task 12: Tests du listener (AC: #5)
  - [ ] Test: `JobExecutionTrackerTest.shouldLogStartTime()`
  - [ ] Test: `JobExecutionTrackerTest.shouldLogEndTime()`
  - [ ] Test: `JobExecutionTrackerTest.shouldCalculateRecordsProcessed()`
  - [ ] Mocker `ExtractionJobRepository` pour isoler les tests

- [ ] Task 13: Tests des controllers REST (AC: #5)
  - [ ] Test: `JobTriggerControllerTest.shouldTriggerJobViaRest()`
  - [ ] Test: `JobStatusQueryTest.shouldReturnJobStatus()`
  - [ ] Mocker `JobLauncher` et `JobExplorer`

### Phase 6: Tests d'Intégration (4 tests)

- [ ] Task 14: Test d'intégration Spring Batch (AC: #5)
  - [ ] Test: `SpringBatchIntegrationTest.shouldExecuteSimpleJob()`
  - [ ] Utiliser `@SpringBootTest` et `@Testcontainers`
  - [ ] Exécuter un job réel avec données de test

- [ ] Task 15: Test de persistence (AC: #5)
  - [ ] Test: `JobRepositoryIntegrationTest.shouldPersistJobExecution()`
  - [ ] Vérifier que `extraction_jobs` contient les données correctes après exécution

- [ ] Task 16: Test REST API (AC: #5)
  - [ ] Test: `RestJobTriggerIntegrationTest.shouldTriggerJobViaApi()`
  - [ ] Appeler endpoint REST réel, vérifier job exécuté

- [ ] Task 17: Test de gestion d'erreur (AC: #5)
  - [ ] Test: `JobFailureIntegrationTest.shouldLogErrorOnFailure()`
  - [ ] Simuler échec de job, vérifier `error_log` rempli

### Phase 7: Test de Performance (1 test)

- [ ] Task 18: Performance test (AC: #5)
  - [ ] Test: `JobPerformanceTest.shouldCompleteJobIn30Seconds()`
  - [ ] Traiter 100 sample records
  - [ ] Asserter temps d'exécution <30 secondes

### Phase 8: Validation Finale

- [ ] Task 19: Validation ArchUnit (AC: #5)
  - [ ] Vérifier que domain/ ne dépend pas de Spring Batch
  - [ ] Vérifier que adapters dépendent des ports
  - [ ] Tests ArchUnit existants (Story 1.1-bis) doivent toujours passer

- [ ] Task 20: Coverage et Documentation (AC: #5)
  - [ ] Exécuter JaCoCo, vérifier coverage ≥85%
  - [ ] Lister tous les fichiers créés/modifiés
  - [ ] Documenter configuration Spring Batch dans README

## Dev Notes

### Architecture Hexagonale - Contraintes Critiques

**🚨 RÈGLES ABSOLUES (Validées par ArchUnit):**

1. **Domain purity** : `domain/` ne doit JAMAIS importer :
   - `org.springframework.*`
   - `org.springframework.batch.*`
   - `jakarta.persistence.*`

2. **Dependency direction** :
   ```
   REST Controller → DataIngestionUseCase (port inbound)
                  → ExtractionJobRepository (port outbound)

   Batch Listener → ExtractionJobRepository (port outbound)
                  → ExtractionJobEntityMapper
                  → ExtractionJobEntity (adapter/entity)
   ```

3. **Ports are interfaces** :
   - `domain/port/inbound/DataIngestionUseCase.java` : Interface pure Java
   - `domain/port/outbound/ExtractionJobRepository.java` : Interface pure Java
   - Implémentations dans `adapter/` layer uniquement

4. **Entity separation** :
   - Domain model : `domain/model/ExtractionJob.java` (POJO pur)
   - JPA entity : `adapter/outbound/persistence/entity/ExtractionJobEntity.java`
   - Mapper : `ExtractionJobEntityMapper.toEntity()` / `toDomain()`

### Structure de Fichiers Établie (Story 1.1-bis)

**Fichiers Existants à Réutiliser:**
```
src/main/java/com/healthapp/
├── domain/
│   ├── model/
│   │   ├── ExtractionJob.java          ← Domaine model (POJO)
│   │   └── ExtractionStatus.java       ← Enum (PENDING, RUNNING, COMPLETED, FAILED)
│   ├── port/
│   │   ├── inbound/
│   │   │   └── ExtractionJobManagementUseCase.java  ← Use case existant
│   │   └── outbound/
│   │       └── ExtractionJobRepository.java  ← Repository port
│   └── service/
│       └── ExtractionJobManagementService.java  ← Service domaine pur
├── adapter/
│   ├── outbound/
│   │   └── persistence/
│   │       ├── entity/
│   │       │   └── ExtractionJobEntity.java  ← JPA entity
│   │       ├── mapper/
│   │       │   └── ExtractionJobEntityMapper.java  ← Mapper
│   │       ├── JpaExtractionJobRepositoryAdapter.java  ← Adapter
│   │       └── SpringDataExtractionJobRepository.java  ← Spring Data repo
├── config/
│   └── DomainConfig.java  ← Configuration existante pour injection de dépendances
```

**Nouveaux Fichiers à Créer pour Story 1.2:**
```
src/main/java/com/healthapp/
├── adapter/
│   ├── inbound/
│   │   ├── rest/
│   │   │   ├── JobTriggerController.java       ← REST controller
│   │   │   ├── JobStatusController.java        ← REST controller
│   │   │   ├── dto/
│   │   │   │   ├── JobExecutionResponse.java   ← DTO
│   │   │   │   └── JobStatusResponse.java      ← DTO
│   │   │   └── mapper/
│   │   │       └── JobResponseMapper.java      ← DTO mapper
│   │   └── batch/
│   │       ├── listener/
│   │       │   └── JobExecutionListener.java   ← Spring Batch listener
│   │       ├── DataIngestionJobService.java    ← Use case impl
│   │       └── SampleJobConfiguration.java     ← Sample job for testing
├── config/
│   └── BatchConfiguration.java  ← Spring Batch config (@EnableBatchProcessing)
└── domain/
    └── port/
        └── inbound/
            └── DataIngestionUseCase.java  ← Nouvelle interface use case (si nécessaire)
```

**Migration Flyway:**
```
src/main/resources/db/migration/
└── V3__create_spring_batch_tables.sql  ← Tables métadonnées Spring Batch
```

### Schéma Base de Données

**Table `extraction_jobs` (Existante - Story 1.1):**
```sql
CREATE TABLE extraction_jobs (
    id BIGSERIAL PRIMARY KEY,
    source VARCHAR(50) NOT NULL,          -- 'USDA', 'CIQUAL', etc.
    status VARCHAR(20) NOT NULL,          -- PENDING, RUNNING, COMPLETED, FAILED
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    error_log TEXT,
    version VARCHAR(20),
    records_processed INTEGER DEFAULT 0,
    records_failed INTEGER DEFAULT 0,
    execution_time_ms BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

**Tables Spring Batch (Nouvelles - Story 1.2):**
- `BATCH_JOB_INSTANCE` : Instances de jobs
- `BATCH_JOB_EXECUTION` : Exécutions de jobs
- `BATCH_STEP_EXECUTION` : Exécutions de steps
- `BATCH_JOB_EXECUTION_CONTEXT` : Contexte d'exécution

### Configuration Spring Batch - Exemple

**BatchConfiguration.java:**
```java
package com.healthapp.config;

import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.repository.support.JobRepositoryFactoryBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import javax.sql.DataSource;

@Configuration
@EnableBatchProcessing
public class BatchConfiguration {

    @Bean
    public JobRepository jobRepository(DataSource dataSource) throws Exception {
        JobRepositoryFactoryBean factory = new JobRepositoryFactoryBean();
        factory.setDataSource(dataSource);
        factory.setTransactionManager(transactionManager);
        factory.afterPropertiesSet();
        return factory.getObject();
    }

    // Job beans will be defined in separate configuration classes
}
```

**SampleJobConfiguration.java (pour tests):**
```java
package com.healthapp.adapter.inbound.batch;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class SampleJobConfiguration {

    @Bean
    public Job sampleJob(JobRepository jobRepository, Step sampleStep) {
        return new JobBuilder("sampleJob", jobRepository)
            .start(sampleStep)
            .build();
    }

    @Bean
    public Step sampleStep(JobRepository jobRepository,
                          PlatformTransactionManager transactionManager) {
        return new StepBuilder("sampleStep", jobRepository)
            .tasklet((contribution, chunkContext) -> {
                System.out.println("Executing sample step");
                return RepeatStatus.FINISHED;
            }, transactionManager)
            .build();
    }
}
```

### Job Execution Listener - Exemple

**JobExecutionListener.java:**
```java
package com.healthapp.adapter.inbound.batch.listener;

import com.healthapp.domain.model.ExtractionJob;
import com.healthapp.domain.model.ExtractionStatus;
import com.healthapp.domain.port.outbound.ExtractionJobRepository;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class JobExecutionTrackerListener implements JobExecutionListener {

    private final ExtractionJobRepository extractionJobRepository;

    public JobExecutionTrackerListener(ExtractionJobRepository extractionJobRepository) {
        this.extractionJobRepository = extractionJobRepository;
    }

    @Override
    public void beforeJob(JobExecution jobExecution) {
        // Créer enregistrement dans extraction_jobs
        ExtractionJob job = new ExtractionJob();
        job.setSource(jobExecution.getJobParameters().getString("source", "UNKNOWN"));
        job.setStatus(ExtractionStatus.RUNNING);
        job.setStartTime(LocalDateTime.now());

        ExtractionJob saved = extractionJobRepository.save(job);

        // Stocker ID dans execution context pour afterJob()
        jobExecution.getExecutionContext().putLong("extractionJobId", saved.getId());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        Long extractionJobId = jobExecution.getExecutionContext().getLong("extractionJobId");
        ExtractionJob job = extractionJobRepository.findById(extractionJobId).orElseThrow();

        // Mettre à jour status et end_time
        job.setEndTime(LocalDateTime.now());
        job.setStatus(jobExecution.getStatus().isUnsuccessful()
            ? ExtractionStatus.FAILED
            : ExtractionStatus.COMPLETED);

        // En cas d'échec, capturer erreur
        if (job.getStatus() == ExtractionStatus.FAILED) {
            Throwable exception = jobExecution.getAllFailureExceptions().stream()
                .findFirst()
                .orElse(null);
            if (exception != null) {
                job.setErrorLog(formatException(exception));
            }
        }

        extractionJobRepository.save(job);
    }

    private String formatException(Throwable exception) {
        // Format stack trace avec contexte
        StringBuilder sb = new StringBuilder();
        sb.append(exception.getMessage()).append("\n");
        for (StackTraceElement element : exception.getStackTrace()) {
            sb.append("  at ").append(element.toString()).append("\n");
        }
        return sb.toString();
    }
}
```

### REST Controller - Exemple

**JobTriggerController.java:**
```java
package com.healthapp.adapter.inbound.rest;

import com.healthapp.adapter.inbound.rest.dto.JobExecutionResponse;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/jobs")
public class JobTriggerController {

    private final JobLauncher jobLauncher;
    private final Map<String, Job> jobs; // Injectés par Spring

    public JobTriggerController(JobLauncher jobLauncher, Map<String, Job> jobs) {
        this.jobLauncher = jobLauncher;
        this.jobs = jobs;
    }

    @PostMapping("/trigger/{jobName}")
    public ResponseEntity<JobExecutionResponse> triggerJob(
            @PathVariable String jobName,
            @RequestParam(required = false) String source) {

        // Vérifier si job existe
        Job job = jobs.get(jobName);
        if (job == null) {
            return ResponseEntity.badRequest().build();
        }

        // Créer parameters avec timestamp unique (pour éviter duplicates)
        JobParameters parameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .addString("source", source != null ? source : "UNKNOWN")
            .toJobParameters();

        try {
            JobExecution execution = jobLauncher.run(job, parameters);

            JobExecutionResponse response = new JobExecutionResponse(
                execution.getId(),
                execution.getJobInstance().getJobName(),
                execution.getStartTime(),
                execution.getStatus().name()
            );

            return ResponseEntity.accepted().body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
```

### Test Coverage Strategy

**Unit Tests (6 tests - Sans contexte Spring):**
1. `BatchJobConfigTest.shouldDefineJobCorrectly()` - Mock JobRepository
2. `JobExecutionTrackerTest.shouldLogStartTime()` - Mock ExtractionJobRepository
3. `JobExecutionTrackerTest.shouldLogEndTime()` - Vérifier mise à jour status
4. `JobExecutionTrackerTest.shouldCalculateRecordsProcessed()` - Mock metrics
5. `JobTriggerControllerTest.shouldTriggerJobViaRest()` - Mock JobLauncher
6. `JobStatusQueryTest.shouldReturnJobStatus()` - Mock JobExplorer

**Integration Tests (4 tests - Avec Spring + Testcontainers):**
1. `SpringBatchIntegrationTest.shouldExecuteSimpleJob()` - Exécuter sample job
2. `JobRepositoryIntegrationTest.shouldPersistJobExecution()` - Vérifier DB
3. `RestJobTriggerIntegrationTest.shouldTriggerJobViaApi()` - REST endpoint E2E
4. `JobFailureIntegrationTest.shouldLogErrorOnFailure()` - Simuler échec

**Performance Test (1 test):**
1. `JobPerformanceTest.shouldCompleteJobIn30Seconds()` - 100 records

**Coverage Target:** ≥85% (domaine 95%+, adapters 85%+, config 100%)

### Dependencies pom.xml

**Ajouter au pom.xml:**
```xml
<!-- Spring Batch -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-batch</artifactId>
</dependency>

<!-- Spring Retry (pour futures stories avec retry logic) -->
<dependency>
    <groupId>org.springframework.retry</groupId>
    <artifactId>spring-retry</artifactId>
</dependency>

<!-- AspectJ Weaver (pour @Retryable) -->
<dependency>
    <groupId>org.aspectj</groupId>
    <artifactId>aspectjweaver</artifactId>
</dependency>

<!-- Spring Batch Test (pour tests) -->
<dependency>
    <groupId>org.springframework.batch</groupId>
    <artifactId>spring-batch-test</artifactId>
    <scope>test</scope>
</dependency>
```

### Previous Story Intelligence

**Key Learnings from Story 1.1-bis:**

1. **Architecture Hexagonale Stricte** :
   - Domain model : `ExtractionJob.java` est un POJO pur (pas d'annotations JPA)
   - JPA Entity : `ExtractionJobEntity.java` dans `adapter/outbound/persistence/entity/`
   - Mapper : `ExtractionJobEntityMapper` pour conversion bidirectionnelle
   - Repository port : `ExtractionJobRepository` interface dans `domain/port/outbound/`
   - Repository adapter : `JpaExtractionJobRepositoryAdapter` implémente le port

2. **Patterns Établis** :
   - Injection par constructeur (pas @Autowired)
   - Services domaine purs (pas @Service, configurés via @Bean dans DomainConfig)
   - Tests ArchUnit pour valider les règles d'architecture
   - Coverage: domaine services 95%+, mappers 94%+

3. **Testing Approach** :
   - Unit tests : Tests purs sans Spring (mock repositories)
   - Integration tests : `@SpringBootTest` + `@Testcontainers` pour PostgreSQL
   - ArchUnit tests : Validation des dépendances domain/adapter

4. **Fichiers Réutilisables** :
   - `ExtractionJob` domain model
   - `ExtractionStatus` enum (PENDING, RUNNING, COMPLETED, FAILED)
   - `ExtractionJobRepository` port interface
   - `JpaExtractionJobRepositoryAdapter` implémentation
   - Tests ArchUnit existants (à maintenir)

**Code Review Learnings (Story 1.1-bis):**
- Toujours supprimer les fichiers legacy après migration
- Marquer les repositories legacy comme `@Deprecated` si gardés
- Documenter la file list complète dans "Dev Agent Record"
- Ajouter un change log détaillé
- 74 tests passants, coverage 60% (domaine 95%)

### Technical Stack

**Versions:**
- Spring Boot: 3.2.2
- Spring Batch: 5.1.1 (inclus dans Spring Boot 3.2.2)
- Spring Retry: 2.0.4
- Java: 17
- PostgreSQL: 15+
- Testcontainers: 1.19.3
- JUnit 5: 5.10.1
- ArchUnit: 1.2.1

### References

**Architecture:**
- [Source: _bmad-output/planning-artifacts/architecture-mvp.md#Architecture Hexagonale]
- [Source: _bmad-output/planning-artifacts/architecture-mvp.md#Spring Batch Configuration]

**Stories Précédentes:**
- [Source: _bmad-output/implementation-artifacts/1-1-project-foundation-database-setup.md#Story 1.1 Database Setup]
- [Source: _bmad-output/implementation-artifacts/1-1-bis-hexagonal-architecture-migration.md#Hexagonal Architecture]

**Epic:**
- [Source: _bmad-output/planning-artifacts/epic-01-data-foundation.md#Story 1.2]

**Documentation Externe:**
- Spring Batch 5.x Documentation: https://docs.spring.io/spring-batch/docs/5.1.x/reference/html/
- Spring Batch Testing: https://docs.spring.io/spring-batch/docs/5.1.x/reference/html/testing.html

---

## Dev Agent Record

### Agent Model Used

_À remplir par l'agent dev lors de l'implémentation_

### Implementation Notes

_À remplir par l'agent dev_

### File List

_À remplir par l'agent dev avec la liste complète des fichiers créés/modifiés_

### Completion Notes

_À remplir par l'agent dev_

---

**Story créée par BMad Scrum Master Workflow 📋**
**Status: done - Prêt pour implémentation par Dev Agent**
