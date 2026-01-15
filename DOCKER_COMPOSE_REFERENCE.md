# Finance Tracker Platform - Docker Compose Command Reference
# Comprehensive guide for managing services with new configuration

# ==============================================================================
# 🚀 BASIC DOCKER-COMPOSE COMMANDS
# ==============================================================================

# === STARTING SERVICES ===

# Start all services in detached mode (background)
docker-compose up -d

# Start specific services only
docker-compose up -d backend ml-service
docker-compose up -d postgres redis
docker-compose up -d grafana prometheus

# Start with specific profile (monitoring, tools, etc.)
docker-compose --profile monitoring up -d
docker-compose --profile tools up -d

# Start in foreground to see logs (useful for debugging)
docker-compose up

# === STOPPING SERVICES ===

# Stop all services gracefully
docker-compose down

# Stop specific services
docker-compose stop backend ml-service
docker-compose stop postgres

# Stop and remove containers, networks (keeps volumes)
docker-compose down

# Stop and remove everything including volumes
docker-compose down -v

# Force stop (immediate shutdown)
docker-compose kill

# === VIEWING STATUS AND LOGS ===

# View running containers status
docker-compose ps

# View logs for all services
docker-compose logs

# View logs for specific service
docker-compose logs backend
docker-compose logs ml-service
docker-compose logs postgres

# View logs with timestamps
docker-compose logs --timestamps

# Follow logs in real-time
docker-compose logs -f
docker-compose logs -f backend

# View last N lines of logs
docker-compose logs --tail=100
docker-compose logs --tail=50 backend

# ==============================================================================
# 🔧 SERVICE MANAGEMENT WITH NEW CONFIGURATION
# ==============================================================================

# === RESTARTING SERVICES AFTER CONFIGURATION CHANGES ===

# Method 1: Restart specific services after .env changes
docker-compose restart backend
docker-compose restart ml-service
docker-compose restart frontend

# Method 2: Graceful restart with configuration reload
docker-compose stop backend ml-service
docker-compose up -d backend ml-service

# Method 3: Complete restart (when major changes made)
docker-compose down
# Update your .env file here
docker-compose up -d

# Method 4: Rolling restart (zero downtime for some services)
docker-compose stop backend
docker-compose up -d backend
docker-compose stop ml-service  
docker-compose up -d ml-service

# === ENVIRONMENT-SPECIFIC DEPLOYMENTS ===

# Deploy Development Environment
cp .env.dev .env
docker-compose down
docker-compose up -d

# Deploy Staging Environment  
cp .env.staging .env
docker-compose down
docker-compose up -d

# Deploy Production Environment
cp .env.production .env
docker-compose down
docker-compose up -d

# Deploy with specific profiles
cp .env.production .env
docker-compose --profile monitoring down
docker-compose --profile monitoring up -d

# === HEALTH CHECKS AND TROUBLESHOOTING ===

# Check service health
docker-compose ps

# Check specific container health
docker inspect --format='{{json .State.Health}}' finance-tracker-backend-1

# View service dependencies
docker-compose config --services

# Validate docker-compose configuration
docker-compose config

# Check resource usage
docker stats
docker-compose top

# ==============================================================================
# 🔄 ADVANCED SERVICE OPERATIONS
# ==============================================================================

# === DATABASE OPERATIONS ===

# Backup PostgreSQL database
docker exec finance-tracker-postgres-1 pg_dump -U postgres finance_tracker > backup.sql

# Restore PostgreSQL database
docker exec -i finance-tracker-postgres-1 psql -U postgres finance_tracker < backup.sql

# Connect to PostgreSQL shell
docker exec -it finance-tracker-postgres-1 psql -U postgres

# Reset database (WARNING: Destroys all data)
docker-compose down -v
docker-compose up -d postgres
# Wait for DB to initialize, then recreate schema

# === CONFIGURATION RELOAD ===

# Reload Nginx configuration without restart
docker exec finance-tracker-nginx-1 nginx -s reload

# Reload application configuration
docker-compose exec backend ./gradlew bootRun  # If using hot-reload

# === SCALING SERVICES ===

# Scale backend services
docker-compose up -d --scale backend=3

# Scale ML services
docker-compose up -d --scale ml-service=2

# Scale with resource limits
docker-compose --compatibility up -d  # Uses deploy.resources from compose file

# ==============================================================================
# 🛠️ DEVELOPMENT WORKFLOW COMMANDS
# ==============================================================================

# === DEVELOPMENT SETUP ===

# Clean start for development
docker-compose down -v --remove-orphans
docker-compose up -d postgres redis
# Wait 30 seconds for databases to initialize
docker-compose up -d backend ml-service
docker-compose up -d frontend

# Hot-reload development (if configured)
docker-compose -f docker-compose.yml -f docker-compose.dev.yml up

# === DEBUGGING ===

# Shell access to running containers
docker-compose exec backend /bin/bash
docker-compose exec ml-service /bin/sh
docker-compose exec postgres sh

# View container environment variables
docker-compose exec backend env
docker-compose exec ml-service printenv

# Network inspection
docker network ls
docker network inspect finance-tracker_default

# Volume inspection
docker volume ls
docker volume inspect finance-tracker_postgres_data

# === TESTING ===

# Run integration tests
docker-compose -f docker-compose.test.yml up --abort-on-container-exit

# Run specific service tests
docker-compose exec backend ./gradlew test
docker-compose exec ml-service pytest

# Performance testing
docker-compose --profile monitoring up -d
# Access Grafana/Prometheus for metrics

# ==============================================================================
# ⚠️ PRODUCTION OPERATIONS
# ==============================================================================

# === PRODUCTION DEPLOYMENT ===

# Zero-downtime deployment
# 1. Deploy new version to staging first
docker-compose -f docker-compose.staging.yml up -d

# 2. Test thoroughly
# 3. Deploy to production with rolling updates
docker-compose --profile production up -d --no-deps --scale backend=2
docker-compose --profile production up -d --no-deps backend

# === MONITORING AND MAINTENANCE ===

# Production health check script
#!/bin/bash
services=("backend" "ml-service" "postgres" "redis")
for service in "${services[@]}"; do
    status=$(docker-compose ps $service --format "table {{.Status}}")
    echo "$service: $status"
done

# Automated backup script
#!/bin/bash
timestamp=$(date +"%Y%m%d_%H%M%S")
docker exec finance-tracker-postgres-1 pg_dump -U postgres finance_tracker \
    > backups/finance_tracker_$timestamp.sql

# Log rotation
docker-compose logs --since=24h --until=now > daily_logs.txt

# ==============================================================================
# 🆘 EMERGENCY PROCEDURES
# ==============================================================================

# === QUICK RECOVERY ===

# Emergency restart all services
docker-compose down && docker-compose up -d

# Emergency database recovery
# 1. Stop all services except database
docker-compose stop backend ml-service frontend
# 2. Backup current database state
docker exec finance-tracker-postgres-1 pg_dump -U postgres finance_tracker > emergency_backup.sql
# 3. Restore from last known good backup
docker exec -i finance-tracker-postgres-1 psql -U postgres finance_tracker < good_backup.sql
# 4. Restart all services
docker-compose up -d

# === ROLLBACK PROCEDURE ===

# Rollback to previous version
# 1. Stop current services
docker-compose down
# 2. Revert configuration files
git checkout HEAD~1 -- docker-compose.yml .env.production
# 3. Restart with previous configuration
docker-compose up -d

# ==============================================================================
# 📋 CHEAT SHEET
# ==============================================================================

# Quick Reference Commands:

# Start everything:           docker-compose up -d
# Stop everything:            docker-compose down
# View logs:                  docker-compose logs -f [service]
# Restart service:            docker-compose restart [service]
# Scale service:              docker-compose up -d --scale [service]=N
# Execute command:            docker-compose exec [service] [command]
# Shell access:               docker-compose exec [service] /bin/bash
# View status:                docker-compose ps
# Validate config:            docker-compose config

# Environment Switching:
# Dev:                        cp .env.dev .env && docker-compose up -d
# Staging:                    cp .env.staging .env && docker-compose up -d  
# Production:                 cp .env.production .env && docker-compose up -d

# ==============================================================================
# 📅 LAST UPDATED: January 14, 2024
# 🔄 REVIEW DATE: Monthly
# ==============================================================================