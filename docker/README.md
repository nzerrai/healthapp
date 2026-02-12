# HealthApp Docker Configuration

This directory contains Docker configuration files for deploying HealthApp.

## Files

### `postgres/`
PostgreSQL database initialization scripts:
- `init-schemas.sql` - Creates `public` (dev) and `healbaseprd` (prd) schemas
- `health-check.sh` - Custom health check script (optional)

### Root Level

- `Dockerfile` - Multi-stage build for Spring Boot application
- `docker-compose.yml` - Complete stack definition with:
  - PostgreSQL 16 (both dev and prd schemas)
  - healthapp-dev application (port 8080)
  - healthapp-prd application (port 8081)
  - PgAdmin for database management (port 5050)

## Quick Start

```bash
# 1. Copy environment configuration
cp .env.docker.dev .env.local

# 2. Edit .env.local with your settings
# Important: Change DB_PASSWORD, PGADMIN_PASSWORD, USDA_API_KEY

# 3. Start all services
docker-compose up -d

# 4. Check status
docker-compose ps

# 5. View logs
docker-compose logs -f healthapp-dev
docker-compose logs -f healthapp-prd
```

## Using the docker-ops Script

For easier management, use the provided script:

```bash
# Start services
./scripts/docker-ops.sh start all

# View logs
./scripts/docker-ops.sh logs prd

# Check health
./scripts/docker-ops.sh health

# Backup database
./scripts/docker-ops.sh db-backup both

# Trigger batch job
./scripts/docker-ops.sh batch-cnf

# Connect to database shell
./scripts/docker-ops.sh db-shell
```

See `DOCKER-DEPLOYMENT-GUIDE.md` for detailed documentation.

## Key Features

✅ **Dual Schema PostgreSQL**: Development and production schemas in single database
✅ **Multi-Stage Build**: Optimized Docker image with reduced size
✅ **Health Checks**: Automatic service health verification
✅ **Non-Root User**: Security best practice (runs as appuser)
✅ **Volume Management**: Persistent data and logs
✅ **PgAdmin Integration**: Easy database management UI
✅ **Environment Isolation**: Separate `.env.docker.dev` and `.env.docker.prd`
✅ **Spring Profiles**: `dev` and `prd` profiles for different configurations

## Development vs Production

### Development (healthapp-dev)
- Port: 8080
- Schema: `public`
- Profile: `dev`
- Logging: DEBUG level
- JPA: Full SQL logging
- Actuator: All endpoints exposed

### Production (healthapp-prd)
- Port: 8081
- Schema: `healbaseprd`
- Profile: `prd`
- Logging: WARN level
- JPA: Optimized batch processing
- Actuator: Limited endpoints (security)

## Database Initialization

When PostgreSQL starts, it automatically:
1. Creates `healbaseprd` schema
2. Configures permissions for `healthapp_user`
3. Creates audit tables
4. Sets up search paths

See `docker/postgres/init-schemas.sql` for details.

## Troubleshooting

### PostgreSQL won't start
```bash
docker-compose logs postgres
# Check password, port conflicts, disk space
```

### Application won't connect to database
```bash
# Check connection string in logs
docker-compose logs healthapp-dev

# Verify database is ready
docker-compose exec postgres pg_isready -U healthapp_user
```

### Ports already in use
```bash
# Check what's using the ports
lsof -i :5432  # PostgreSQL
lsof -i :8080  # Dev app
lsof -i :8081  # Prd app
lsof -i :5050  # PgAdmin

# Or change ports in .env.local:
# DB_PORT=5433
# DEV_PORT=8082
# PRD_PORT=8083
# PGADMIN_PORT=5051
```

## Useful Commands

```bash
# View all services
docker-compose ps

# View service logs
docker-compose logs -f [service-name]

# Connect to database shell
docker-compose exec postgres psql -U healthapp_user -d healthapp

# Execute SQL directly
docker-compose exec postgres psql -U healthapp_user -d healthapp -c "SELECT * FROM public.food LIMIT 1;"

# Backup database
docker-compose exec postgres pg_dump -U healthapp_user -d healthapp > backup.sql

# Stop services
docker-compose stop

# Remove everything (including volumes)
docker-compose down -v
```

## Security Considerations

- Change `DB_PASSWORD`, `PGADMIN_PASSWORD`, and `ACTUATOR_PASSWORD` in `.env.local`
- Don't commit `.env.local` to version control
- Use `.env.docker.prd` for production with strong passwords
- Mount `/tmp/healthapp-data` as read-only for production CSV files
- Restrict PgAdmin access in production (consider removing from docker-compose)
- Use network policies to control inter-container communication

## Resources

- [DOCKER-DEPLOYMENT-GUIDE.md](../DOCKER-DEPLOYMENT-GUIDE.md) - Complete deployment guide
- [docker/postgres/init-schemas.sql](postgres/init-schemas.sql) - Schema initialization
- [Dockerfile](../Dockerfile) - Application Docker image
- [docker-compose.yml](../docker-compose.yml) - Services orchestration
- [scripts/docker-ops.sh](../scripts/docker-ops.sh) - Helper scripts

---

**Last Updated**: February 11, 2026
**Version**: 1.0.0
