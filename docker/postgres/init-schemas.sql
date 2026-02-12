-- Initialize HealthApp Database Schemas
-- This script creates two separate schemas for dev and production environments
-- on the same PostgreSQL instance

-- Enable required extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ============================================================================
-- Development Schema (public - default PostgreSQL schema)
-- ============================================================================
-- The public schema is created by default, but we'll ensure permissions are set

GRANT USAGE ON SCHEMA public TO healthapp_user;
GRANT CREATE ON SCHEMA public TO healthapp_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO healthapp_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT USAGE, SELECT ON SEQUENCES TO healthapp_user;

-- ============================================================================
-- Production Schema (healbaseprd)
-- ============================================================================

-- Create production schema
CREATE SCHEMA IF NOT EXISTS healbaseprd;

-- Set schema for production user
COMMENT ON SCHEMA healbaseprd IS 'Production environment schema for HealthApp';

-- Grant permissions to healthapp_user for production schema
GRANT USAGE ON SCHEMA healbaseprd TO healthapp_user;
GRANT CREATE ON SCHEMA healbaseprd TO healthapp_user;

-- Set default privileges for future objects in production schema
ALTER DEFAULT PRIVILEGES IN SCHEMA healbaseprd GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO healthapp_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA healbaseprd GRANT USAGE, SELECT ON SEQUENCES TO healthapp_user;

-- ============================================================================
-- Create Admin Role (optional, for management tasks)
-- ============================================================================

CREATE ROLE healthapp_admin WITH
    LOGIN
    CREATEDB
    CREATEROLE
    INHERIT
    ENCRYPTED PASSWORD 'healthapp_admin_password';

-- Grant admin privileges on both schemas
GRANT ALL PRIVILEGES ON SCHEMA public TO healthapp_admin;
GRANT ALL PRIVILEGES ON SCHEMA healbaseprd TO healthapp_admin;
GRANT ALL PRIVILEGES ON DATABASE healthapp TO healthapp_admin;

-- ============================================================================
-- Audit/Logging Setup (optional but recommended for production)
-- ============================================================================

-- Create audit table structure (will be used for tracking changes)
CREATE TABLE IF NOT EXISTS public.audit_log (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    schema_name VARCHAR(63) NOT NULL,
    table_name VARCHAR(63) NOT NULL,
    operation VARCHAR(10) NOT NULL,
    user_name VARCHAR(63) NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    old_data JSONB,
    new_data JSONB
);

CREATE TABLE IF NOT EXISTS healbaseprd.audit_log (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    schema_name VARCHAR(63) NOT NULL,
    table_name VARCHAR(63) NOT NULL,
    operation VARCHAR(10) NOT NULL,
    user_name VARCHAR(63) NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    old_data JSONB,
    new_data JSONB
);

-- Grant permissions on audit tables
GRANT SELECT, INSERT ON public.audit_log TO healthapp_user;
GRANT SELECT, INSERT ON healbaseprd.audit_log TO healthapp_user;

-- ============================================================================
-- Database-wide Settings
-- ============================================================================

-- Set timezone to UTC for consistency
ALTER DATABASE healthapp SET timezone = 'UTC';

-- Set search path to include both schemas (with dev first for backwards compatibility)
ALTER USER healthapp_user SET search_path = public, healbaseprd;
ALTER USER healthapp_admin SET search_path = public, healbaseprd;

-- ============================================================================
-- Verification
-- ============================================================================

-- Display summary of created schemas
\echo '=========================================='
\echo 'HealthApp Database Initialization Complete'
\echo '=========================================='
\echo ''
\echo 'Schemas created:'
\echo '  - public (Development environment)'
\echo '  - healbaseprd (Production environment)'
\echo ''
\echo 'Users configured:'
\echo '  - healthapp_user: Application user (read/write access)'
\echo '  - healthapp_admin: Admin user (full access)'
\echo ''
\echo 'Connection strings:'
\echo '  - Dev:  jdbc:postgresql://localhost:5432/healthapp'
\echo '  - Prd:  jdbc:postgresql://localhost:5432/healthapp?currentSchema=healbaseprd'
\echo ''
\echo '=========================================='
