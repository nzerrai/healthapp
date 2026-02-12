package com.healthapp.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Pure domain entity for ExtractionJob - NO framework dependencies
 * This is the core business model for tracking data extraction jobs
 */
public class ExtractionJob {

    private Long id;
    private String source;
    private ExtractionStatus status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String errorLog;
    private String version;
    private Integer recordsProcessed;
    private Integer recordsFailed;
    private Long executionTimeMs;

    // Default constructor
    public ExtractionJob() {
    }

    // Full constructor (with ID for mapping from persistence)
    public ExtractionJob(Long id, String source, ExtractionStatus status, LocalDateTime startTime,
                         LocalDateTime endTime, String errorLog, String version,
                         Integer recordsProcessed, Integer recordsFailed, Long executionTimeMs) {
        this.id = id;
        this.source = source;
        this.status = status;
        this.startTime = startTime;
        this.endTime = endTime;
        this.errorLog = errorLog;
        this.version = version;
        this.recordsProcessed = recordsProcessed;
        this.recordsFailed = recordsFailed;
        this.executionTimeMs = executionTimeMs;
    }

    // Business constructor (without ID for new jobs)
    public ExtractionJob(String source, ExtractionStatus status, LocalDateTime startTime) {
        this(null, source, status, startTime, null, null, null, 0, 0, null);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public ExtractionStatus getStatus() {
        return status;
    }

    public void setStatus(ExtractionStatus status) {
        this.status = status;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getErrorLog() {
        return errorLog;
    }

    public void setErrorLog(String errorLog) {
        this.errorLog = errorLog;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public Integer getRecordsProcessed() {
        return recordsProcessed;
    }

    public void setRecordsProcessed(Integer recordsProcessed) {
        this.recordsProcessed = recordsProcessed;
    }

    public Integer getRecordsFailed() {
        return recordsFailed;
    }

    public void setRecordsFailed(Integer recordsFailed) {
        this.recordsFailed = recordsFailed;
    }

    public Long getExecutionTimeMs() {
        return executionTimeMs;
    }

    public void setExecutionTimeMs(Long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ExtractionJob that = (ExtractionJob) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "ExtractionJob{" +
                "id=" + id +
                ", source='" + source + '\'' +
                ", status=" + status +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", version='" + version + '\'' +
                '}';
    }
}
