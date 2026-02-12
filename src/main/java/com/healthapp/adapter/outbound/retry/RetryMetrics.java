package com.healthapp.adapter.outbound.retry;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Metrics collection for retry operations.
 * AC#5: Retry Metrics & Monitoring
 *
 * Tracks:
 * - Total retry attempts per adapter
 * - Success rate
 * - Average retry count per successful request
 * - Circuit breaker state changes
 * - Time spent in backoff
 *
 * Story 1.7: Retry Logic & Error Handling
 *
 * Optional component - can be injected or created manually.
 */
public class RetryMetrics {

    private final MeterRegistry meterRegistry;
    private final ConcurrentHashMap<String, AdapterMetrics> adapterMetrics = new ConcurrentHashMap<>();

    /**
     * Create metrics collector with optional MeterRegistry.
     * If meterRegistry is null, metrics will be tracked but not exported to Prometheus.
     */
    public RetryMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    /**
     * Create metrics collector without MeterRegistry.
     * Useful for testing or when Prometheus integration is not needed.
     */
    public RetryMetrics() {
        this.meterRegistry = null;
    }

    /**
     * Record a retry attempt.
     */
    public void recordAttempt(String adapterName, boolean success) {
        AdapterMetrics metrics = getOrCreateMetrics(adapterName);
        metrics.recordAttempt(success);
    }

    /**
     * Record retry count for a successful operation.
     */
    public void recordRetryCount(String adapterName, int retryCount) {
        AdapterMetrics metrics = getOrCreateMetrics(adapterName);
        metrics.recordRetryCount(retryCount);
    }

    /**
     * Record time spent in backoff.
     */
    public void recordBackoffTime(String adapterName, long backoffMs) {
        AdapterMetrics metrics = getOrCreateMetrics(adapterName);
        metrics.recordBackoffTime(backoffMs);
    }

    /**
     * Record circuit breaker state change.
     */
    public void recordCircuitBreakerStateChange(String adapterName, CircuitBreaker.State state) {
        AdapterMetrics metrics = getOrCreateMetrics(adapterName);
        metrics.recordCircuitBreakerStateChange(state);
    }

    /**
     * Get metrics for an adapter.
     */
    public AdapterMetrics getMetrics(String adapterName) {
        return adapterMetrics.getOrDefault(adapterName, new AdapterMetrics(adapterName, meterRegistry));
    }

    private AdapterMetrics getOrCreateMetrics(String adapterName) {
        return adapterMetrics.computeIfAbsent(adapterName,
            name -> new AdapterMetrics(name, meterRegistry));
    }

    /**
     * Per-adapter metrics tracking.
     */
    public static class AdapterMetrics {
        private final String adapterName;
        private final Counter attemptCounter;
        private final Counter successCounter;
        private final Counter failureCounter;
        private final Timer backoffTimer;
        private final Counter circuitBreakerOpenCounter;
        private final Counter circuitBreakerClosedCounter;
        private final AtomicLong totalRetryCount = new AtomicLong(0);
        private final AtomicLong successfulOperations = new AtomicLong(0);

        public AdapterMetrics(String adapterName, MeterRegistry meterRegistry) {
            this.adapterName = adapterName;

            // Only register metrics if MeterRegistry is available
            if (meterRegistry != null) {
                this.attemptCounter = Counter.builder("retry.attempts")
                    .tag("adapter", adapterName)
                    .description("Total number of request attempts")
                    .register(meterRegistry);

                this.successCounter = Counter.builder("retry.success")
                    .tag("adapter", adapterName)
                    .description("Number of successful requests")
                    .register(meterRegistry);

                this.failureCounter = Counter.builder("retry.failures")
                    .tag("adapter", adapterName)
                    .description("Number of failed requests after all retries exhausted")
                    .register(meterRegistry);

                this.backoffTimer = Timer.builder("retry.backoff.time")
                    .tag("adapter", adapterName)
                    .description("Time spent in backoff delays")
                    .register(meterRegistry);

                this.circuitBreakerOpenCounter = Counter.builder("circuit.breaker.open")
                    .tag("adapter", adapterName)
                    .description("Number of times circuit breaker transitioned to OPEN")
                    .register(meterRegistry);

                this.circuitBreakerClosedCounter = Counter.builder("circuit.breaker.closed")
                    .tag("adapter", adapterName)
                    .description("Number of times circuit breaker transitioned to CLOSED (recovery)")
                    .register(meterRegistry);
            } else {
                // No-op counters and timers when MeterRegistry is not available
                this.attemptCounter = null;
                this.successCounter = null;
                this.failureCounter = null;
                this.backoffTimer = null;
                this.circuitBreakerOpenCounter = null;
                this.circuitBreakerClosedCounter = null;
            }
        }

        public void recordAttempt(boolean success) {
            if (attemptCounter != null) attemptCounter.increment();
            if (success) {
                if (successCounter != null) successCounter.increment();
                successfulOperations.incrementAndGet();
            } else {
                if (failureCounter != null) failureCounter.increment();
            }
        }

        public void recordRetryCount(int retryCount) {
            totalRetryCount.addAndGet(retryCount);
        }

        public void recordBackoffTime(long backoffMs) {
            if (backoffTimer != null) {
                backoffTimer.record(java.time.Duration.ofMillis(backoffMs));
            }
        }

        public void recordCircuitBreakerStateChange(CircuitBreaker.State state) {
            switch (state) {
                case OPEN -> {
                    if (circuitBreakerOpenCounter != null) circuitBreakerOpenCounter.increment();
                }
                case CLOSED -> {
                    if (circuitBreakerClosedCounter != null) circuitBreakerClosedCounter.increment();
                }
                default -> {} // HALF_OPEN is transient, not counted
            }
        }

        public double getSuccessRate() {
            if (attemptCounter == null) return 0.0;
            long attempts = (long) attemptCounter.count();
            if (attempts == 0) return 0.0;
            return successCounter.count() / attempts;
        }

        public double getAverageRetriesPerSuccess() {
            long successes = successfulOperations.get();
            if (successes == 0) return 0.0;
            return (double) totalRetryCount.get() / successes;
        }

        public String getMetricsReport() {
            long attempts = attemptCounter != null ? (long) attemptCounter.count() : 0;
            return String.format(
                "Adapter: %s, Attempts: %d, Success Rate: %.1f%%, Avg Retries: %.2f",
                adapterName, attempts, getSuccessRate() * 100, getAverageRetriesPerSuccess()
            );
        }
    }
}
