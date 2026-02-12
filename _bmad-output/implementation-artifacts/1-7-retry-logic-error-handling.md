# Story 1.7: Retry Logic & Error Handling

Status: ready-for-dev

## Story

As a **Data Engineer**,
I want **centralized retry logic and error handling for all data source adapters**,
So that **transient failures are handled gracefully and production stability is improved**.

## Acceptance Criteria

### AC#1: Centralized Retry Policy Interface
**Given** all adapters have individual retry strategies
**When** implementing centralized retry logic
**Then** create a RetryPolicy port interface
**And** all adapters use the same retry contract
**And** retry behavior is configurable per adapter

### AC#2: Circuit Breaker Pattern Implementation
**Given** APIs can fail temporarily or permanently
**When** circuit breaker is active
**Then** requests are rejected immediately (fail-fast)
**And** recovery attempts are made periodically
**And** metrics track circuit breaker state changes

### AC#3: Exponential Backoff with Jitter
**Given** transient failures (429, 5xx errors)
**When** retry is triggered
**Then** exponential backoff delays are applied (1s, 2s, 4s, 8s...)
**And** random jitter is added (±10%)
**And** maximum retry count is configurable (default 3)
**And** maximum total time is enforced

### AC#4: Custom Exception Hierarchy
**Given** various adapter failures
**When** errors occur
**Then** custom exception types classify failures:
- **RetryableException**: Temporary failures (429, timeout, connection reset)
- **CircuitBreakerOpenException**: Service unavailable (circuit broken)
- **PermanentException**: Permanent failures (auth, invalid data)
- **ConfigurationException**: Configuration issues
**And** each exception type suggests remediation

### AC#5: Retry Metrics & Monitoring
**Given** retry logic is active
**When** retry operations occur
**Then** metrics are collected:
- Total retry attempts per adapter
- Success rate (success / total)
- Average retry count per successful request
- Circuit breaker state changes
- Time spent in backoff
**And** metrics are exportable to Prometheus

### AC#6: Integration with All Adapters
**Given** 5 existing adapters (CIQUAL, USDA, CNF, PFAF, Dukes)
**When** centralized retry is deployed
**Then** all adapters use the new retry logic
**And** existing retry strategies are replaced
**And** no behavior change for end users
**And** test coverage ≥85%

## Tasks / Subtasks

### Task 1: Design Retry Architecture
- [ ] 1.1 Define RetryPolicy port interface
- [ ] 1.2 Design CircuitBreakerState (CLOSED, OPEN, HALF_OPEN)
- [ ] 1.3 Plan exception hierarchy
- [ ] 1.4 Define configuration model
- [ ] 1.5 Create architecture decision document

### Task 2: Core Retry Components
- [ ] 2.1 Create RetryPolicy interface
- [ ] 2.2 Implement SimpleRetryPolicy (fixed retry count)
- [ ] 2.3 Implement ExponentialBackoffRetryPolicy
- [ ] 2.4 Add jitter calculation
- [ ] 2.5 Implement retry executor/handler

### Task 3: Circuit Breaker Implementation
- [ ] 3.1 Create CircuitBreaker interface
- [ ] 3.2 Implement CircuitBreakerState management
- [ ] 3.3 Implement failure threshold logic
- [ ] 3.4 Implement recovery/half-open logic
- [ ] 3.5 Add circuit breaker event logging

### Task 4: Exception Hierarchy
- [ ] 4.1 Create RetryableException
- [ ] 4.2 Create CircuitBreakerOpenException
- [ ] 4.3 Create PermanentException
- [ ] 4.4 Create ConfigurationException
- [ ] 4.5 Add remediation hints to each exception

### Task 5: Configuration Management
- [ ] 5.1 Create RetryConfiguration class
- [ ] 5.2 Add @ConfigurationProperties for retry settings
- [ ] 5.3 Create RetryConfigurer interface
- [ ] 5.4 Implement per-adapter configuration
- [ ] 5.5 Add application.yml defaults

### Task 6: Metrics & Monitoring
- [ ] 6.1 Create RetryMetrics class
- [ ] 6.2 Integrate Micrometer for metrics export
- [ ] 6.3 Create Prometheus-compatible endpoint
- [ ] 6.4 Implement metric counters (attempts, successes, failures)
- [ ] 6.5 Add circuit breaker state metrics

### Task 7: Adapter Integration
- [ ] 7.1 Refactor CIQUAL adapter to use centralized retry
- [ ] 7.2 Refactor USDA adapter to use centralized retry
- [ ] 7.3 Refactor CNF adapter to use centralized retry
- [ ] 7.4 Refactor PFAF adapter to use centralized retry
- [ ] 7.5 Refactor Dukes adapter to use centralized retry

### Task 8: Unit Tests (≥85% coverage)
- [ ] 8.1 Test RetryPolicy implementations
- [ ] 8.2 Test exponential backoff calculations
- [ ] 8.3 Test circuit breaker state transitions
- [ ] 8.4 Test exception classification
- [ ] 8.5 Test configuration loading
- [ ] 8.6 Test metrics collection

### Task 9: Integration Tests
- [ ] 9.1 Test retry with mock API (429 errors)
- [ ] 9.2 Test circuit breaker with failing service
- [ ] 9.3 Test recovery after circuit breaker opens
- [ ] 9.4 Test timeout + retry behavior
- [ ] 9.5 Test metrics export to Prometheus format

### Task 10: Documentation & Deployment
- [ ] 10.1 Create retry configuration guide
- [ ] 10.2 Document metrics and monitoring
- [ ] 10.3 Create migration guide for adapters
- [ ] 10.4 Add JavaDoc to all public classes
- [ ] 10.5 Update production deployment documentation

## Dev Notes

### Technical Decisions

**Retry vs Circuit Breaker:**
- Retry: For transient failures (timeout, 429, connection reset)
- Circuit Breaker: For cascading failures (service down, auth failures)
- Combined: Retry first, if exhausted triggers circuit breaker

**Exception Handling Strategy:**
- Checked exceptions: RetryableException (checked)
- Unchecked exceptions: Permanent/Configuration exceptions (unchecked)
- Spring's @Retryable vs custom: Custom for more control

**Configuration Approach:**
- Spring @ConfigurationProperties for easy YAML binding
- Per-adapter override via configuration
- Sensible defaults (max retries=3, max time=60s, initial backoff=1s)

### References

**Similar Patterns:**
- Spring Retry: spring.io/projects/spring-retry
- Resilience4j: resilience4j.readme.io/docs/circuitbreaker
- Guava Retrying: github.com/rholder/guava-retrying

**Existing Adapter Patterns to Consolidate:**
- CiqualRetryStrategy → Use centralized RetryPolicy
- UsadRetryStrategy → Use centralized RetryPolicy
- CnfRetryStrategy → Use centralized RetryPolicy
- PfafRetryStrategy → Use centralized RetryPolicy
- DukesRetryStrategy → Use centralized RetryPolicy

## File List

**To Create (8 files):**
- adapter/outbound/retry/RetryPolicy.java (port)
- adapter/outbound/retry/SimpleRetryPolicy.java
- adapter/outbound/retry/ExponentialBackoffRetryPolicy.java
- adapter/outbound/retry/CircuitBreaker.java
- adapter/outbound/retry/RetryMetrics.java
- adapter/outbound/retry/exception/RetryableException.java
- adapter/outbound/retry/exception/CircuitBreakerOpenException.java
- adapter/outbound/retry/exception/PermanentException.java

**To Modify (5 files):**
- adapter/outbound/datasource/ciqual/CiqualItemReader.java
- adapter/outbound/datasource/usda/UsadFdcApiClient.java
- adapter/outbound/datasource/cnf/CnfItemReader.java
- adapter/outbound/datasource/pfaf/PfafApiClient.java
- adapter/outbound/datasource/dukes/DukesApiClient.java

**Tests (6 files):**
- test/java/com/healthapp/adapter/outbound/retry/RetryPolicyTest.java
- test/java/com/healthapp/adapter/outbound/retry/ExponentialBackoffTest.java
- test/java/com/healthapp/adapter/outbound/retry/CircuitBreakerTest.java
- test/java/com/healthapp/adapter/outbound/retry/RetryMetricsTest.java
- test/java/com/healthapp/adapter/outbound/retry/AdapterRetryIntegrationTest.java
- test/java/com/healthapp/adapter/outbound/retry/PrometheusMetricsTest.java

## Implementation Sequence

**Phase 1: Foundation (Days 1-2)**
- Create retry policy interfaces
- Implement simple retry logic
- Basic exception hierarchy
- Unit test coverage

**Phase 2: Advanced Features (Day 2-3)**
- Circuit breaker implementation
- Exponential backoff with jitter
- Metrics and monitoring
- Integration tests

**Phase 3: Adapter Migration (Day 3-4)**
- Refactor each adapter to use centralized retry
- Verify existing tests pass
- Full integration testing

## Testing Standards

**Coverage Target:** ≥85%

**Test Scenarios:**
- Successful request (no retry needed)
- Transient failure then success (after 1-3 retries)
- Permanent failure (no retry)
- Circuit breaker open (fail-fast)
- Circuit breaker recovery (half-open state)
- Backoff timing verification
- Jitter randomness (within ±10%)
- Metrics accuracy
- Configuration loading

---

**Story Status:** ready-for-dev
**Estimated Effort:** 3-4 days
**Created:** 2026-02-11
**Ready For:** Implementation planning
