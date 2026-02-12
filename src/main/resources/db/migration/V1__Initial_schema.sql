-- Create foods table
CREATE TABLE foods (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    source VARCHAR(50) NOT NULL,
    extraction_date TIMESTAMP NOT NULL,
    metadata JSONB
);

CREATE INDEX idx_foods_source ON foods(source);
CREATE INDEX idx_foods_extraction_date ON foods(extraction_date);

-- Create extraction_jobs table
CREATE TABLE extraction_jobs (
    id BIGSERIAL PRIMARY KEY,
    source VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    error_log TEXT,
    version VARCHAR(20)
);

CREATE INDEX idx_extraction_jobs_source ON extraction_jobs(source);
CREATE INDEX idx_extraction_jobs_status ON extraction_jobs(status);
