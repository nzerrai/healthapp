# HealthApp Docker Deployment Guide

## Overview

This guide explains how to deploy HealthApp using Docker and Docker Compose with dual-schema PostgreSQL configuration.

### Architecture

- **Database**: Single PostgreSQL 16 instance with two schemas:
  - `public` - Development environment
  - `healbaseprd` - Production environment

- **Applications**: Two Spring Boot instances:
  - `healthapp-dev` (port 8080) - Connected to `public` schema
  - `healthapp-prd` (port 8081) - Connected to `healbaseprd` schema

- **Management**: PgAdmin for database visualization and management (port 5050)

---

## Quick Start

### Prerequisites

- Docker & Docker Compose (version 3.9+)
- At least 4GB RAM available
- Port 5432 (PostgreSQL), 8080, 8081, 5050 available

### 1. Setup Configuration

```bash
# Copy development environment config
cp .env.docker.dev .env.local

# OR for production
cp .env.docker.prd .env.local
```

Edit `.env.local` and set your values:
```bash
DB_PASSWORD=your_secure_password
PGADMIN_PASSWORD=your_pgadmin_password
USDA_API_KEY=your_usda_api_key
```

### 2. Build and Start Services

```bash
# Start all services (PostgreSQL + Dev + Prd + PgAdmin)
docker-compose up -d

# Or build fresh
docker-compose up -d --build

# View logs
docker-compose logs -f

# View specific service logs
docker-compose logs -f healthapp-dev
docker-compose logs -f healthapp-prd
docker-compose logs -f postgres
```

### 3. Verify Services

```bash
# Check service status
docker-compose ps

# Test development app
curl http://localhost:8080/actuator/health

# Test production app
curl http://localhost:8081/actuator/health

# Access PgAdmin
# URL: http://localhost:5050
# Email: admin@healthapp.local
# Password: (as set in .env.local)
```

---

## Database Schema Setup

### Automatic Initialization

When PostgreSQL starts for the first time, it automatically runs `/docker/postgres/init-schemas.sql` which:

1. Creates the `healbaseprd` production schema
2. Sets up permissions for `healthapp_user` and `healthapp_admin`
3. Creates audit tables in both schemas
4. Configures search paths and defaults

### Manual Schema Verification

```bash
# Connect to PostgreSQL
docker-compose exec postgres psql -U healthapp_user -d healthapp

# List schemas
\dn

# Connect to development schema
\c healthapp public

# Connect to production schema
\c healthapp healbaseprd

# List tables in current schema
\dt

# Exit
\q
```

---

## Development Workflow

### Running Dev Environment Only

```bash
# Start only database and dev app
docker-compose up -d postgres healthapp-dev

# Tail logs
docker-compose logs -f healthapp-dev
```

### Development Database Operations

```bash
# Create a backup of dev schema
docker-compose exec postgres pg_dump \
  -U healthapp_user \
  -d healthapp \
  -n public \
  > backups/healthapp-dev-backup.sql

# Restore from backup
docker-compose exec -T postgres psql \
  -U healthapp_user \
  -d healthapp \
  < backups/healthapp-dev-backup.sql

# Execute SQL directly in dev schema
docker-compose exec postgres psql \
  -U healthapp_user \
  -d healthapp \
  -c "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public';"
```

### Running Batch Jobs in Dev

```bash
# Trigger CNF ingestion
curl -X POST http://localhost:8080/api/admin/jobs/trigger/cnfIngestionJob \
  -H "Content-Type: application/json" \
  -u admin:admin123

# Trigger CoFID ingestion
curl -X POST http://localhost:8080/api/admin/jobs/trigger/cofidIngestionJob \
  -H "Content-Type: application/json" \
  -u admin:admin123

# Check job status
curl http://localhost:8080/api/batch/jobs/status \
  -u admin:admin123
```

---

## Production Workflow

### Running Production Environment

```bash
# Start only database and prd app (no dev, no pgadmin)
docker-compose up -d postgres healthapp-prd

# Or use production compose file
docker-compose -f docker-compose.yml up -d postgres healthapp-prd
```

### Production Database Operations

```bash
# Create a backup of production schema
docker-compose exec postgres pg_dump \
  -U healthapp_user \
  -d healthapp \
  -n healbaseprd \
  > backups/healthapp-prd-backup-$(date +%Y%m%d-%H%M%S).sql

# Restore production schema
docker-compose exec -T postgres psql \
  -U healthapp_user \
  -d healthapp \
  < backups/healthapp-prd-backup-latest.sql

# Check production schema size
docker-compose exec postgres psql \
  -U healthapp_user \
  -d healthapp \
  -c "SELECT schemaname, pg_size_pretty(sum(pg_total_relation_size(schemaname||'.'||tablename))::bigint) AS size FROM pg_tables GROUP BY schemaname;"
```

### Production Batch Jobs

```bash
# Trigger CNF ingestion in production
curl -X POST http://localhost:8081/api/admin/jobs/trigger/cnfIngestionJob \
  -H "Content-Type: application/json" \
  -u admin:admin123

# Monitor progress
curl http://localhost:8081/api/foods/statistics \
  -u admin:admin123 | jq '.canadianSources'

# Check AC#3 compliance
curl http://localhost:8081/api/foods/quality-metrics \
  -u admin:admin123 | jq '.canadian'
```

---

## Database Management with PgAdmin

### Initial Setup

1. Navigate to http://localhost:5050
2. Login with email: `admin@healthapp.local` and password from `.env.local`

### Adding PostgreSQL Server

1. In PgAdmin, click "Add New Server"
2. Fill in:
   - **Name**: HealthApp PostgreSQL
   - **Hostname**: postgres
   - **Port**: 5432
   - **Username**: healthapp_user
   - **Password**: (from .env.local)
3. Click "Save"

### Managing Schemas

- In PgAdmin, navigate to: `Servers > HealthApp > Databases > healthapp > Schemas`
- You should see:
  - `public` (development)
  - `healbaseprd` (production)
  - `information_schema`, `pg_catalog`, `pg_toast`

### Running Queries

1. Right-click the database and select "Query Tool"
2. Execute SQL:
```sql
-- Count tables in public schema
SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public';

-- Count tables in production schema
SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'healbaseprd';

-- Compare data between schemas
SELECT
  (SELECT COUNT(*) FROM public.food) AS public_foods,
  (SELECT COUNT(*) FROM healbaseprd.food) AS prd_foods;
```

---

## Migration to Production

### Step 1: Prepare Production Data

```bash
# Create data directory for production CSV files
mkdir -p ./data
cp /path/to/cnf-foods.csv ./data/
cp /path/to/cofid-foods.csv ./data/

# Update .env.local with production paths
CNF_CSV_PATH=file:/tmp/healthapp-data/cnf-foods.csv
COFID_CSV_PATH=file:/tmp/healthapp-data/cofid-foods.csv
```

### Step 2: Deploy to Production

```bash
# Use production environment file
export $(cat .env.docker.prd | xargs)

# Start production stack (database + app + pgadmin)
docker-compose up -d

# Verify health
docker-compose exec healthapp-prd curl -s http://localhost:8080/actuator/health | jq '.'
```

### Step 3: Initialize Production Data

```bash
# Trigger initial CNF ingestion
curl -X POST http://localhost:8081/api/admin/jobs/trigger/cnfIngestionJob \
  -H "Content-Type: application/json" \
  -u admin:admin123 \
  -w "\nStatus: %{http_code}\n"

# Wait for job to complete (check logs)
docker-compose logs healthapp-prd | grep -i "Step"

# Check results
curl http://localhost:8081/api/foods/statistics -u admin:admin123 | jq '.canadianSources.cnf'
```

### Step 4: Validate Production Quality Metrics

```bash
# Check AC#3 compliance
curl http://localhost:8081/api/foods/quality-metrics -u admin:admin123 | jq '.canadian'

# Expected output:
# {
#   "energyCoverage": 99.0,
#   "micronutrientCoverage": 87.5,
#   "requiredFieldsCompletion": 100.0,
#   "acCompliance": true
# }
```

---

## Monitoring and Troubleshooting

### View Logs

```bash
# All services
docker-compose logs -f

# Specific service (last 100 lines)
docker-compose logs -f --tail=100 healthapp-prd

# With timestamps
docker-compose logs -f -t healthapp-dev

# Filter by keyword
docker-compose logs healthapp-prd | grep -i error
```

### Health Checks

```bash
# Check database health
docker-compose exec postgres pg_isready -U healthapp_user

# Check dev app health
curl -s http://localhost:8080/actuator/health | jq '.'

# Check production app health
curl -s http://localhost:8081/actuator/health | jq '.'

# Check metrics
curl -s http://localhost:8080/actuator/metrics | jq '.names'
```

### Common Issues

#### PostgreSQL Connection Failed

```bash
# Check if service is running
docker-compose ps postgres

# Check PostgreSQL logs
docker-compose logs postgres

# Restart service
docker-compose restart postgres

# Verify credentials in .env.local
grep DB_PASSWORD .env.local
```

#### Application Won't Start

```bash
# Check application logs
docker-compose logs healthapp-prd

# Common causes:
# 1. Database not ready - wait 30-60 seconds
# 2. Wrong schema in connection string
# 3. Flyway migration failed - check logs

# Rebuild and restart
docker-compose up -d --build healthapp-prd
```

#### High Memory Usage

```bash
# Check stats
docker stats

# Reduce JVM memory if needed (edit docker-compose.yml)
# Change: -Xmx2g -Xms1g to -Xmx1g -Xms512m

# Restart with new settings
docker-compose up -d --build
```

---

## Data Backup and Restore

### Daily Backup Script

```bash
#!/bin/bash
# Create backups directory
mkdir -p backups

# Backup both schemas
TIMESTAMP=$(date +%Y%m%d-%H%M%S)

# Backup dev
docker-compose exec -T postgres pg_dump \
  -U healthapp_user -d healthapp -n public \
  > backups/healthapp-dev-${TIMESTAMP}.sql

# Backup prd
docker-compose exec -T postgres pg_dump \
  -U healthapp_user -d healthapp -n healbaseprd \
  > backups/healthapp-prd-${TIMESTAMP}.sql

echo "Backups created: backups/healthapp-{dev,prd}-${TIMESTAMP}.sql"
```

### Restore from Backup

```bash
# Restore production schema
docker-compose exec -T postgres psql \
  -U healthapp_user -d healthapp \
  < backups/healthapp-prd-20260211-143000.sql
```

---

## Cleanup and Reset

### Stop All Services

```bash
# Stop without removing volumes
docker-compose stop

# Stop and remove volumes (WARNING: deletes data!)
docker-compose down -v

# Stop specific service
docker-compose stop healthapp-prd
```

### Reset Development Database

```bash
# Remove only dev schema data (careful!)
docker-compose exec postgres psql \
  -U healthapp_user \
  -d healthapp \
  -c "DROP SCHEMA public CASCADE; CREATE SCHEMA public;"

# Flyway will recreate schema on next restart
docker-compose restart healthapp-dev
```

### Full System Reset

```bash
# WARNING: This deletes all data!
docker-compose down -v

# Remove images
docker-compose down --rmi all

# Start fresh
docker-compose up -d
```

---

## Production Deployment Checklist

- [ ] `.env.local` configured with strong passwords
- [ ] Data files in `./data` directory
- [ ] PostgreSQL volume permissions correct
- [ ] Both schemas created successfully
- [ ] Dev app health check passes
- [ ] Production app health check passes
- [ ] PgAdmin accessible (optional but recommended)
- [ ] Firewall rules allow ports 8080, 8081
- [ ] Database backup created before migration
- [ ] CNF/CoFID job triggered and completed
- [ ] AC#3 metrics validated (≥90% energy, ≥85% micros)
- [ ] Production logs monitored for errors
- [ ] Metrics endpoint available for monitoring

---

## Support & Issues

For issues with:
- **Docker/Compose**: Check [Docker Documentation](https://docs.docker.com/)
- **PostgreSQL**: Check [PostgreSQL Docs](https://www.postgresql.org/docs/)
- **Spring Boot**: Check [Spring Docs](https://spring.io/projects/spring-boot)
- **HealthApp**: Check project logs and health endpoints

---

**Last Updated**: February 11, 2026
**Version**: 1.0.0-RELEASE
**Docker Compose Version**: 3.9
