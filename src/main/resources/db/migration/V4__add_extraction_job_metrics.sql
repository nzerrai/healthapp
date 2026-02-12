-- Add metrics columns to extraction_jobs table
-- Story 1.2: Spring Batch ETL Framework - Job execution tracking

ALTER TABLE extraction_jobs
    ADD COLUMN records_processed INTEGER DEFAULT 0,
    ADD COLUMN records_failed INTEGER DEFAULT 0,
    ADD COLUMN execution_time_ms BIGINT;

-- Add index for performance queries
CREATE INDEX idx_extraction_jobs_execution_time ON extraction_jobs(execution_time_ms);

COMMENT ON COLUMN extraction_jobs.records_processed IS 'Number of records successfully processed';
COMMENT ON COLUMN extraction_jobs.records_failed IS 'Number of records that failed processing';
COMMENT ON COLUMN extraction_jobs.execution_time_ms IS 'Total execution time in milliseconds';
