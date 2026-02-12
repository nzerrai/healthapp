#!/bin/bash

# HealthApp Docker Operations Script
# Simplifies common Docker Compose tasks

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
DOCKER_COMPOSE="docker-compose -f ${PROJECT_ROOT}/docker-compose.yml"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Helper functions
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Usage
usage() {
    cat << EOF
HealthApp Docker Operations Script

Usage: $(basename "$0") <command> [options]

Commands:
    start [env]           Start services (dev, prd, all) - default: all
    stop [service]        Stop services
    restart [service]     Restart services
    logs [service]        View logs (dev, prd, postgres, pgadmin, all) - default: all
    status                Show service status
    health                Check health of all services
    build [service]       Build Docker images
    reset                 Reset all services and volumes (WARNING: deletes data!)

    db-shell              Connect to PostgreSQL shell
    db-backup [schema]    Backup database (public, healbaseprd, both) - default: both
    db-restore <file>     Restore database from backup
    db-query <sql>        Execute SQL query

    batch-cnf             Trigger CNF ingestion job
    batch-cofid           Trigger CoFID ingestion job
    batch-pfaf            Trigger PFAF ingestion job
    batch-dukes           Trigger Duke's ingestion job
    batch-status          Check batch job status

    pgadmin-url           Print PgAdmin URL
    dev-url               Print Dev app URL
    prd-url               Print Production app URL

    help                  Show this help message

Examples:
    $(basename "$0") start dev              # Start only development environment
    $(basename "$0") logs prd               # View production app logs
    $(basename "$0") db-backup both         # Backup both schemas
    $(basename "$0") batch-cnf              # Trigger CNF job in development

EOF
}

# Check if .env.local exists
check_env() {
    if [[ ! -f "${PROJECT_ROOT}/.env.local" ]]; then
        log_warning ".env.local not found. Copying from .env.docker.dev"
        cp "${PROJECT_ROOT}/.env.docker.dev" "${PROJECT_ROOT}/.env.local"
        log_info "Please edit .env.local with your configuration"
    fi
}

# Load environment
load_env() {
    set -a
    [[ -f "${PROJECT_ROOT}/.env.local" ]] && source "${PROJECT_ROOT}/.env.local"
    set +a
}

# ============ Commands ============

cmd_start() {
    local env="${1:-all}"
    check_env
    load_env

    log_info "Starting services: $env"

    case $env in
        dev)
            $DOCKER_COMPOSE up -d postgres healthapp-dev
            log_success "Development environment started"
            ;;
        prd)
            $DOCKER_COMPOSE up -d postgres healthapp-prd
            log_success "Production environment started"
            ;;
        all|*)
            $DOCKER_COMPOSE up -d
            log_success "All services started"
            ;;
    esac

    sleep 5
    cmd_status
}

cmd_stop() {
    local service="${1:-}"

    log_info "Stopping services..."

    if [[ -z "$service" ]]; then
        $DOCKER_COMPOSE stop
    else
        $DOCKER_COMPOSE stop "$service"
    fi

    log_success "Services stopped"
}

cmd_restart() {
    local service="${1:-}"

    log_info "Restarting services..."

    if [[ -z "$service" ]]; then
        $DOCKER_COMPOSE restart
    else
        $DOCKER_COMPOSE restart "$service"
    fi

    sleep 5
    log_success "Services restarted"
}

cmd_logs() {
    local service="${1:-}"
    local lines="${2:-100}"

    case $service in
        "")
            $DOCKER_COMPOSE logs -f --tail=$lines
            ;;
        all)
            $DOCKER_COMPOSE logs -f
            ;;
        *)
            $DOCKER_COMPOSE logs -f --tail=$lines "$service"
            ;;
    esac
}

cmd_status() {
    log_info "Service Status:"
    $DOCKER_COMPOSE ps

    echo ""
    log_info "Service URLs:"
    cmd_dev_url
    cmd_prd_url
    cmd_pgadmin_url
}

cmd_health() {
    log_info "Checking service health..."

    # Database
    if $DOCKER_COMPOSE exec -T postgres pg_isready -U healthapp_user &> /dev/null; then
        log_success "PostgreSQL: OK"
    else
        log_error "PostgreSQL: FAILED"
    fi

    # Dev App
    if curl -sf http://localhost:8080/actuator/health &> /dev/null; then
        log_success "Dev App: OK (http://localhost:8080)"
    else
        log_error "Dev App: FAILED or not running"
    fi

    # Production App
    if curl -sf http://localhost:8081/actuator/health &> /dev/null; then
        log_success "Prd App: OK (http://localhost:8081)"
    else
        log_error "Prd App: FAILED or not running"
    fi
}

cmd_build() {
    local service="${1:-}"

    log_info "Building Docker images..."

    if [[ -z "$service" ]]; then
        $DOCKER_COMPOSE build
    else
        $DOCKER_COMPOSE build "$service"
    fi

    log_success "Build complete"
}

cmd_reset() {
    log_warning "WARNING: This will delete all data and volumes!"
    read -p "Type 'YES' to confirm: " confirm

    if [[ "$confirm" != "YES" ]]; then
        log_info "Reset cancelled"
        return 1
    fi

    log_info "Resetting all services..."
    $DOCKER_COMPOSE down -v
    log_success "Reset complete"
}

cmd_db_shell() {
    log_info "Connecting to PostgreSQL..."
    $DOCKER_COMPOSE exec postgres psql -U healthapp_user -d healthapp
}

cmd_db_backup() {
    local schema="${1:-both}"
    local timestamp=$(date +%Y%m%d-%H%M%S)
    mkdir -p "${PROJECT_ROOT}/backups"

    log_info "Backing up database (schema: $schema)..."

    case $schema in
        public)
            log_info "Backing up public schema..."
            $DOCKER_COMPOSE exec -T postgres pg_dump \
                -U healthapp_user -d healthapp -n public \
                > "${PROJECT_ROOT}/backups/healthapp-dev-${timestamp}.sql"
            log_success "Backup: backups/healthapp-dev-${timestamp}.sql"
            ;;
        healbaseprd)
            log_info "Backing up healbaseprd schema..."
            $DOCKER_COMPOSE exec -T postgres pg_dump \
                -U healthapp_user -d healthapp -n healbaseprd \
                > "${PROJECT_ROOT}/backups/healthapp-prd-${timestamp}.sql"
            log_success "Backup: backups/healthapp-prd-${timestamp}.sql"
            ;;
        both|*)
            log_info "Backing up both schemas..."
            $DOCKER_COMPOSE exec -T postgres pg_dump \
                -U healthapp_user -d healthapp \
                > "${PROJECT_ROOT}/backups/healthapp-full-${timestamp}.sql"
            log_success "Backup: backups/healthapp-full-${timestamp}.sql"
            ;;
    esac
}

cmd_db_restore() {
    local file="${1:?Backup file required}"

    if [[ ! -f "$file" ]]; then
        log_error "File not found: $file"
        return 1
    fi

    log_warning "WARNING: This will restore database from backup!"
    read -p "Type 'YES' to confirm: " confirm

    if [[ "$confirm" != "YES" ]]; then
        log_info "Restore cancelled"
        return 1
    fi

    log_info "Restoring from: $file"
    $DOCKER_COMPOSE exec -T postgres psql \
        -U healthapp_user -d healthapp < "$file"

    log_success "Restore complete"
}

cmd_db_query() {
    local sql="${1:?SQL query required}"

    log_info "Executing query: $sql"
    $DOCKER_COMPOSE exec postgres psql \
        -U healthapp_user -d healthapp \
        -c "$sql"
}

cmd_batch_cnf() {
    load_env
    local port="${DEV_PORT:-8080}"
    log_info "Triggering CNF ingestion job on port $port..."

    curl -X POST "http://localhost:${port}/api/admin/jobs/trigger/cnfIngestionJob" \
        -H "Content-Type: application/json" \
        -u "admin:${ACTUATOR_PASSWORD:-admin123}" \
        -w "\nStatus: %{http_code}\n"

    log_success "Job triggered"
}

cmd_batch_cofid() {
    load_env
    local port="${DEV_PORT:-8080}"
    log_info "Triggering CoFID ingestion job on port $port..."

    curl -X POST "http://localhost:${port}/api/admin/jobs/trigger/cofidIngestionJob" \
        -H "Content-Type: application/json" \
        -u "admin:${ACTUATOR_PASSWORD:-admin123}" \
        -w "\nStatus: %{http_code}\n"

    log_success "Job triggered"
}

cmd_batch_status() {
    load_env
    local port="${DEV_PORT:-8080}"
    log_info "Checking batch job status..."

    curl -s "http://localhost:${port}/api/foods/statistics" \
        -u "admin:${ACTUATOR_PASSWORD:-admin123}" | jq '.'
}

cmd_pgadmin_url() {
    load_env
    local port="${PGADMIN_PORT:-5050}"
    echo -e "${BLUE}PgAdmin:${NC} http://localhost:${port}"
    echo "  Email: admin@healthapp.local"
    echo "  Password: ${PGADMIN_PASSWORD:-admin123}"
}

cmd_dev_url() {
    load_env
    local port="${DEV_PORT:-8080}"
    echo -e "${BLUE}Dev App:${NC} http://localhost:${port}"
    echo "  Health: http://localhost:${port}/actuator/health"
}

cmd_prd_url() {
    load_env
    local port="${PRD_PORT:-8081}"
    echo -e "${BLUE}Prd App:${NC} http://localhost:${port}"
    echo "  Health: http://localhost:${port}/actuator/health"
}

# ============ Main ============

main() {
    if [[ $# -eq 0 ]]; then
        usage
        exit 0
    fi

    local command="$1"
    shift

    case "$command" in
        start)
            cmd_start "$@"
            ;;
        stop)
            cmd_stop "$@"
            ;;
        restart)
            cmd_restart "$@"
            ;;
        logs)
            cmd_logs "$@"
            ;;
        status)
            cmd_status
            ;;
        health)
            cmd_health
            ;;
        build)
            cmd_build "$@"
            ;;
        reset)
            cmd_reset
            ;;
        db-shell)
            cmd_db_shell
            ;;
        db-backup)
            cmd_db_backup "$@"
            ;;
        db-restore)
            cmd_db_restore "$@"
            ;;
        db-query)
            cmd_db_query "$@"
            ;;
        batch-cnf)
            cmd_batch_cnf
            ;;
        batch-cofid)
            cmd_batch_cofid
            ;;
        batch-status)
            cmd_batch_status
            ;;
        pgadmin-url)
            cmd_pgadmin_url
            ;;
        dev-url)
            cmd_dev_url
            ;;
        prd-url)
            cmd_prd_url
            ;;
        help)
            usage
            ;;
        *)
            log_error "Unknown command: $command"
            usage
            exit 1
            ;;
    esac
}

main "$@"
