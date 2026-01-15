# Finance Tracker Platform ML Service Deployment Guide

## Overview
This document provides instructions for deploying the Finance Tracker Platform ML service to various environments including local, staging, and production.

## Deployment Environments

### Local Development
For local development and testing purposes.

#### Prerequisites
- Python 3.8+
- Docker (optional)

#### Deployment Steps
1. Follow the setup guide in SETUP.md
2. Run the application locally:
   ```bash
   uvicorn main:app --reload --host 0.0.0.0 --port 8000
   ```

### Staging Environment
For testing in an environment that mirrors production.

#### Infrastructure Requirements
- 2 CPU cores
- 4 GB RAM
- Load balancer
- SSL certificate
- Database server

#### Deployment Steps
1. Set up infrastructure using Terraform or manually
2. Deploy application using Docker containers
3. Configure environment-specific settings
4. Run integration tests

### Production Environment
For live usage with real users and data.

#### Infrastructure Requirements
- 4+ CPU cores
- 8+ GB RAM
- Auto-scaling group
- Load balancer with SSL termination
- Database cluster with replication
- Monitoring and alerting systems
- Backup systems

## Deployment Methods

### Docker Deployment

#### Building the Image
```bash
# Build the production image
docker build -t finance-tracker-ml-service:latest -f deployment/docker/Dockerfile.prod .

# Tag for your registry
docker tag finance-tracker-ml-service:latest your-registry/finance-tracker-ml-service:latest
```

#### Running with Docker
```bash
# Run a single container
docker run -d \
  --name ml-service \
  -p 8000:8000 \
  -e DATABASE_URL=postgresql://user:pass@db-host:5432/ml_db \
  -e API_KEY=your-production-api-key \
  -e SECRET_KEY=your-long-secret-key \
  -v /local/models:/app/models \
  -v /local/logs:/app/logs \
  finance-tracker-ml-service:latest
```

#### Running with Docker Compose
```bash
# Use the production compose file
docker-compose -f deployment/docker/docker-compose.prod.yml up -d

# View logs
docker-compose -f deployment/docker/docker-compose.prod.yml logs -f
```

### Kubernetes Deployment

#### Prerequisites
- Kubernetes cluster (v1.19+)
- kubectl configured
- Helm (optional but recommended)

#### Deployment Steps
1. Apply the ConfigMap:
   ```bash
   kubectl apply -f deployment/kubernetes/configmap.yaml
   ```

2. Apply the Deployment:
   ```bash
   kubectl apply -f deployment/kubernetes/deployment.yaml
   ```

3. Apply the Service:
   ```bash
   kubectl apply -f deployment/kubernetes/service.yaml
   ```

4. Verify the deployment:
   ```bash
   kubectl get pods
   kubectl get services
   kubectl logs -l app=ml-service
   ```

#### Scaling the Application
```bash
# Scale the deployment
kubectl scale deployment ml-service --replicas=3

# Set up auto-scaling
kubectl autoscale deployment ml-service --cpu-percent=70 --min=2 --max=10
```

### Terraform Infrastructure Deployment

#### Prerequisites
- Terraform v1.0+
- Appropriate cloud provider CLI configured (AWS CLI, Azure CLI, etc.)

#### Deployment Steps
1. Navigate to the Terraform directory:
   ```bash
   cd deployment/terraform
   ```

2. Initialize Terraform:
   ```bash
   terraform init
   ```

3. Review the execution plan:
   ```bash
   terraform plan
   ```

4. Apply the configuration:
   ```bash
   terraform apply
   ```

5. Verify the infrastructure is created:
   ```bash
   terraform show
   ```

## Environment Configuration

### Environment Variables
Required environment variables for each environment:

#### Common Variables
```env
DATABASE_URL=postgresql://user:pass@host:5432/db
API_KEY=your-api-key
SECRET_KEY=your-secret-key
LOG_LEVEL=INFO
MODEL_STORAGE_PATH=/app/models
```

#### Production-Specific Variables
```env
LOG_LEVEL=WARNING
SENTRY_DSN=https://your-sentry-dsn
NEW_RELIC_LICENSE_KEY=your-license-key
HEALTH_CHECK_TIMEOUT=30
MAX_WORKERS=4
```

### Configuration Management
Store configuration securely using:
- Kubernetes Secrets for sensitive data
- Environment variables for non-sensitive configuration
- Configuration files mounted as volumes for complex configurations

## CI/CD Pipeline

### GitHub Actions Example
Create `.github/workflows/deploy.yml`:

```yaml
name: Deploy ML Service

on:
  push:
    branches: [main]
  pull_request:
    branches: [main]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
    - uses: actions/checkout@v2
    - name: Set up Python
      uses: actions/setup-python@v2
      with:
        python-version: 3.8
    - name: Install dependencies
      run: |
        python -m pip install --upgrade pip
        pip install -r requirements.txt
        pip install pytest pytest-cov
    - name: Run tests
      run: |
        pytest tests/ --cov=src/

  build-and-push:
    needs: test
    runs-on: ubuntu-latest
    if: github.ref == 'refs/heads/main'
    steps:
    - name: Checkout
      uses: actions/checkout@v2
    - name: Set up Docker Buildx
      uses: docker/setup-buildx-action@v1
    - name: Login to Container Registry
      uses: docker/login-action@v1
      with:
        username: ${{ secrets.DOCKER_USERNAME }}
        password: ${{ secrets.DOCKER_PASSWORD }}
    - name: Build and push
      uses: docker/build-push-action@v2
      with:
        context: .
        file: ./deployment/docker/Dockerfile.prod
        push: true
        tags: your-registry/finance-tracker-ml-service:${{ github.sha }}

  deploy-staging:
    needs: build-and-push
    runs-on: ubuntu-latest
    if: github.ref == 'refs/heads/main'
    steps:
    - name: Deploy to staging
      run: echo "Deploy to staging environment"
      # Add deployment steps here
```

## Health Checks and Monitoring

### Health Check Endpoint
The service exposes a health check endpoint at `/health`:
```bash
curl http://your-service-domain/health
```

Expected response:
```json
{
  "status": "healthy",
  "timestamp": "2023-01-01T12:00:00Z",
  "version": "1.0.0",
  "dependencies": {
    "database": "connected",
    "models_loaded": 3
  }
}
```

### Readiness and Liveness Probes (Kubernetes)
Configure probes in your Kubernetes deployment:

```yaml
livenessProbe:
  httpGet:
    path: /health
    port: 8000
  initialDelaySeconds: 60
  periodSeconds: 30
  timeoutSeconds: 10

readinessProbe:
  httpGet:
    path: /ready
    port: 8000
  initialDelaySeconds: 30
  periodSeconds: 10
  timeoutSeconds: 5
```

## Rollback Procedures

### Docker Rollback
```bash
# Stop current container
docker stop ml-service
docker rm ml-service

# Run previous version
docker run -d \
  --name ml-service \
  -p 8000:8000 \
  finance-tracker-ml-service:previous-tag
```

### Kubernetes Rollback
```bash
# View rollout history
kubectl rollout history deployment/ml-service

# Rollback to previous version
kubectl rollout undo deployment/ml-service

# Rollback to specific revision
kubectl rollout undo deployment/ml-service --to-revision=2
```

## Post-Deployment Verification

After deployment, verify:

1. Service is accessible:
   ```bash
   curl http://your-service-endpoint/health
   ```

2. All models are loaded:
   ```bash
   curl http://your-service-endpoint/models
   ```

3. Database connectivity:
   ```bash
   curl http://your-service-endpoint/db-status
   ```

4. Monitor logs for any errors:
   ```bash
   # Kubernetes
   kubectl logs -l app=ml-service
   
   # Docker
   docker logs ml-service
   ```

## Security Considerations

1. Use HTTPS with TLS termination
2. Implement API rate limiting
3. Secure API keys and sensitive data
4. Regular security scanning of images
5. Network segmentation and firewall rules
6. Regular updates and patches