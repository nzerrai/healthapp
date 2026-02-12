# HealthApp Docker Setup Summary

**Date**: February 11, 2026
**Version**: 1.0.0-RELEASE
**Status**: ✅ Complete & Ready for Deployment

---

## Overview

Complete Docker containerization of HealthApp with dual PostgreSQL schemas for simultaneous development and production environments.

### Architecture

```
┌─────────────────────────────────────────────┐
│         Docker Network (bridge)             │
├─────────────────────────────────────────────┤
│                                             │
│  ┌──────────────┐    ┌──────────────┐      │
│  │ healthapp-dev│    │healthapp-prd │      │
│  │  Port 8080   │    │  Port 8081   │      │
│  │ Profile: dev │    │ Profile: prd │      │
│  └──────┬───────┘    └──────┬───────┘      │
│         │                   │               │
│         └───────────┬───────┘               │
│                     │                       │
│            ┌────────▼────────┐              │
│            │  PostgreSQL 16  │              │
│            │  Port 5432      │              │
│            ├─────────────────┤              │
│            │ Schemas:        │              │
│            │ • public (dev)  │              │
│            │ • healbaseprd   │              │
│            │   (production)  │              │
│            └────────┬────────┘              │
│                     │                       │
│            ┌────────▼────────┐              │
│            │    PgAdmin      │              │
│            │   Port 5050     │              │
│            │  (Management)   │              │
│            └─────────────────┘              │
│                                             │
└─────────────────────────────────────────────┘
```

---

## Files Created

### Docker Configuration

| File | Purpose | Size |
|------|---------|------|
| `Dockerfile` | Multi-stage build for Spring Boot | 45 lines |
| `docker-compose.yml` | Service orchestration (2 apps, DB, PgAdmin) | 220 lines |
| `.dockerignore` | Build optimization | 45 lines |
| `docker/postgres/init-schemas.sql` | Database schema initialization | 130 lines |
| `docker/README.md` | Docker directory documentation | 180 lines |

### Spring Boot Profiles

| File | Environment | Schema | Port |
|------|-------------|--------|------|
| `application-dev.properties` | Development | `public` | 8080 |
| `application-prd.properties` | Production | `healbaseprd` | 8081 |

### Environment Configuration

| File | Purpose |
|------|---------|
| `.env.docker.dev` | Development environment variables |
| `.env.docker.prd` | Production environment variables |

### Management Scripts

| File | Purpose |
|------|---------|
| `scripts/docker-ops.sh` | Helper script for common Docker operations |

### Documentation

| File | Purpose |
|------|---------|
| `DOCKER-DEPLOYMENT-GUIDE.md` | Complete deployment guide (400+ lines) |
| `DOCKER-SETUP-SUMMARY.md` | This file - quick reference |

---

## Quick Start

### 1. Prerequisites
```bash
# Verify Docker and Docker Compose are installed
docker --version
docker-compose --version

# Verify at least 4GB RAM available
free -h
```

### 2. Configuration
```bash
# Copy environment file
cp .env.docker.dev .env.local

# Edit with your values
nano .env.local
# Set: DB_PASSWORD, PGADMIN_PASSWORD, USDA_API_KEY
```

### 3. Start Services
```bash
# Build and start all services
docker-compose up -d

# Check status
docker-compose ps

# View logs
docker-compose logs -f
```

### 4. Access Applications
```
Development: http://localhost:8080
Production:  http://localhost:8081
PgAdmin:     http://localhost:5050
Database:    localhost:5432
```

---

## Environment Comparison

### Development (healthapp-dev)

```properties
# Connection
SPRING_PROFILES_ACTIVE=dev
DB_URL=jdbc:postgresql://localhost:5432/healthapp
# (uses public schema by default)

# Configuration
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
logging.level.root=INFO
logging.level.com.healthapp=DEBUG

# Actuator
management.endpoints.web.exposure.include=*

# Database
spring.datasource.hikari.maximum-pool-size=5
```

### Production (healthapp-prd)

```properties
# Connection
SPRING_PROFILES_ACTIVE=prd
DB_URL=jdbc:postgresql://localhost:5432/healthapp?currentSchema=healbaseprd

# Configuration
spring.jpa.show-sql=false
logging.level.root=WARN
logging.level.com.healthapp=INFO

# Actuator (Limited)
management.endpoints.web.exposure.include=health,metrics,info

# Database
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=10
```

---

## Database Schema Setup

### Automatic Initialization

When PostgreSQL starts, it automatically:

```sql
-- Creates public schema (dev)
GRANT USAGE ON SCHEMA public TO healthapp_user;

-- Creates production schema
CREATE SCHEMA healbaseprd;
GRANT USAGE ON SCHEMA healbaseprd TO healthapp_user;

-- Creates audit tables in both schemas
CREATE TABLE public.audit_log;
CREATE TABLE healbaseprd.audit_log;

-- Sets default privileges
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO healthapp_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA healbaseprd GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO healthapp_user;
```

### User Permissions

| User | Dev (public) | Prd (healbaseprd) | Purpose |
|------|--------------|-------------------|---------|
| `healthapp_user` | SELECT, INSERT, UPDATE, DELETE | SELECT, INSERT, UPDATE, DELETE | Application user |
| `healthapp_admin` | ALL | ALL | Database administration |

---

## Using the docker-ops Script

```bash
# Make script executable (already done)
chmod +x scripts/docker-ops.sh

# Use the script for common operations
scripts/docker-ops.sh help           # Show all commands
scripts/docker-ops.sh start dev      # Start dev only
scripts/docker-ops.sh logs prd       # View prd logs
scripts/docker-ops.sh health         # Check all health
scripts/docker-ops.sh db-backup both # Backup both schemas
scripts/docker-ops.sh batch-cnf      # Trigger CNF job
```

---

## Ports and URLs

| Service | Port | URL | Credentials |
|---------|------|-----|-------------|
| Dev App | 8080 | http://localhost:8080 | - |
| Prd App | 8081 | http://localhost:8081 | - |
| PostgreSQL | 5432 | localhost:5432 | healthapp_user / (see .env) |
| PgAdmin | 5050 | http://localhost:5050 | admin@healthapp.local / (see .env) |

---

## Health Checks

```bash
# PostgreSQL
curl http://localhost:5432 || docker-compose exec postgres pg_isready

# Dev App
curl http://localhost:8080/actuator/health

# Production App
curl http://localhost:8081/actuator/health

# Batch Jobs Status (Dev)
curl http://localhost:8080/api/foods/statistics -u admin:admin123
```

---

## Data Management

### Backup

```bash
# Both schemas
scripts/docker-ops.sh db-backup both
# Creates: backups/healthapp-full-20260211-143000.sql

# Dev only
scripts/docker-ops.sh db-backup public
# Creates: backups/healthapp-dev-20260211-143000.sql

# Prd only
scripts/docker-ops.sh db-backup healbaseprd
# Creates: backups/healthapp-prd-20260211-143000.sql
```

### Restore

```bash
scripts/docker-ops.sh db-restore backups/healthapp-prd-20260211-143000.sql
```

### Direct SQL Access

```bash
# Connect to database shell
scripts/docker-ops.sh db-shell

# Or using docker-compose directly
docker-compose exec postgres psql -U healthapp_user -d healthapp
```

---

## Batch Job Execution

### Development

```bash
# Trigger CNF ingestion
scripts/docker-ops.sh batch-cnf

# Or manually
curl -X POST http://localhost:8080/api/admin/jobs/trigger/cnfIngestionJob \
  -H "Content-Type: application/json" \
  -u admin:admin123

# Monitor progress
curl http://localhost:8080/api/foods/statistics -u admin:admin123
```

### Production

```bash
# Check production URLs
scripts/docker-ops.sh prd-url

# Trigger on port 8081
curl -X POST http://localhost:8081/api/admin/jobs/trigger/cnfIngestionJob \
  -H "Content-Type: application/json" \
  -u admin:admin123
```

---

## Troubleshooting

### PostgreSQL Connection Failed

```bash
# Check PostgreSQL is running
docker-compose ps postgres

# Check logs
docker-compose logs postgres

# Verify credentials
grep DB_PASSWORD .env.local

# Restart PostgreSQL
docker-compose restart postgres
```

### Application Won't Start

```bash
# Check application logs
docker-compose logs healthapp-dev   # or healthapp-prd

# Common issues:
# 1. Database not ready - wait 30-60 seconds
# 2. Wrong credentials - check .env.local
# 3. Port already in use - change in .env.local

# Restart application
docker-compose restart healthapp-dev
```

### Database Already Exists Error

```bash
# PostgreSQL data might be in old volume
# Clean reset (WARNING: deletes data)
docker-compose down -v
docker-compose up -d

# Or check existing volume
docker volume ls | grep healthapp
```

---

## Production Deployment Checklist

- [ ] `.env.local` configured with strong passwords
- [ ] `DB_PASSWORD` changed from default
- [ ] `PGADMIN_PASSWORD` changed from default
- [ ] `ACTUATOR_PASSWORD` changed from default
- [ ] CSV data files placed in `./data` directory
- [ ] Port 5432, 8081 not blocked by firewall
- [ ] Docker volumes have sufficient disk space (10GB+ recommended)
- [ ] PostgreSQL backup created before migration
- [ ] Dev environment tested first
- [ ] CNF/CoFID jobs run successfully
- [ ] AC#3 metrics validated (≥90% energy, ≥85% micros)
- [ ] Production logs monitored for errors
- [ ] Health checks passing on all services

---

## Performance Considerations

### Resource Allocation

```yaml
# Recommended Docker resource limits
services:
  postgres:
    deploy:
      resources:
        limits:
          cpus: '2'
          memory: 2G
        reservations:
          cpus: '1'
          memory: 1G

  healthapp-dev:
    deploy:
      resources:
        limits:
          cpus: '1'
          memory: 2G
        reservations:
          cpus: '0.5'
          memory: 1G

  healthapp-prd:
    deploy:
      resources:
        limits:
          cpus: '2'
          memory: 3G
        reservations:
          cpus: '1'
          memory: 2G
```

### JVM Settings

Development:
```
-Xmx2g -Xms1g
```

Production (if needed, edit docker-compose.yml):
```
-Xmx3g -Xms2g
```

---

## Security Considerations

### Secrets Management

Never commit `.env.local` to version control:

```bash
# In .gitignore
.env.local
.env.*.local
```

Use strong passwords:
```bash
# Generate secure password
openssl rand -base64 32
```

### Network Security

Docker network is isolated by default. For external access:

```bash
# Only expose necessary ports
ports:
  - "127.0.0.1:8080:8080"  # localhost only
  - "127.0.0.1:5432:5432"  # localhost only
```

### Database Security

- Change default credentials in production
- Disable PgAdmin in production if not needed
- Use SSL for production database connections
- Implement row-level security policies

---

## Maintenance

### Regular Tasks

```bash
# Weekly: Backup
scripts/docker-ops.sh db-backup both

# Monthly: Check logs
docker-compose logs --tail=1000 | grep -i error

# Quarterly: Update PostgreSQL/Alpine
docker-compose pull
docker-compose up -d --build
```

### Log Management

Logs are stored in:
- Dev: `healthapp-logs-dev` volume
- Prd: `healthapp-logs-prd` volume

View logs:
```bash
docker-compose logs -f healthapp-prd
docker-compose logs -f --tail=100 postgres
```

---

## Support & Resources

- **Docker Documentation**: https://docs.docker.com/
- **PostgreSQL Docs**: https://www.postgresql.org/docs/
- **Spring Boot Docs**: https://spring.io/projects/spring-boot
- **Full Guide**: See `DOCKER-DEPLOYMENT-GUIDE.md`

---

## Summary

✅ **Complete Docker setup with:**
- Multi-stage Dockerfile optimized for production
- docker-compose with PostgreSQL, Dev app, Prd app, PgAdmin
- Dual-schema database (public for dev, healbaseprd for prd)
- Environment-specific Spring profiles
- Helper script for common operations
- Comprehensive documentation

**Next Steps:**
1. Configure `.env.local`
2. Run `docker-compose up -d`
3. Access http://localhost:8080 (dev) and http://localhost:8081 (prd)
4. Verify health: http://localhost:8080/actuator/health
5. Trigger batch jobs for data ingestion
6. Monitor via PgAdmin (http://localhost:5050)

**Ready for Production Deployment** 🚀

---

**Created**: February 11, 2026
**Version**: 1.0.0-RELEASE
**Status**: ✅ Complete
