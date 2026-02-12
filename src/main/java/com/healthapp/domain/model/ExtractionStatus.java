package com.healthapp.domain.model;

/**
 * Status values for extraction jobs.
 * Using enum ensures compile-time type safety and prevents typos.
 * This is a domain value object - pure business logic.
 */
public enum ExtractionStatus {
    /** Job is currently running */
    IN_PROGRESS,

    /** Job completed successfully */
    COMPLETED,

    /** Job failed with errors */
    FAILED,

    /** Job was cancelled by user or system */
    CANCELLED
}
