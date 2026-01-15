# Finance Tracker Platform - Complete Combined Structure

## 📁 Full Directory Tree

```
finance-tracker-platform/
├── .env                                  # Shared environment configuration
├── docker-compose.yml                    # Unified Docker Compose (integrates all services)
├── README.md                             # Main platform documentation
├── DEPLOYMENT_SUMMARY.md                 # Deployment summary and instructions
├── .gitignore                           # Git ignore rules
│
├── docs/                                 # Platform-wide documentation
│   ├── ARCHITECTURE.md                  # System architecture and integration
│   └── QUICK_START.md                   # Quick start guide
│
├── scripts/                              # Utility scripts
│   ├── verify-integration.sh            # Integration testing (Bash)
│   └── verify-integration.ps1           # Integration testing (PowerShell)
│
├── backend/                              # Spring Boot Backend Service
│   ├── build/
│   │   └── resources/main/
│   │       ├── .env
│   │       ├── application-dev.yml
│   │       ├── application-prod.yml
│   │       └── application.yml
│   ├── db/changelog/                     # Database migrations
│   │   ├── changes/
│   │   │   ├── 001-create-users-table.yaml
│   │   │   ├── 002-create-categories-table.yaml
│   │   │   ├── 003-create-transactions-table.yaml
│   │   │   ├── 004-create-budgets-table.yaml
│   │   │   ├── 005-create-savings-goals-table.yaml
│   │   │   ├── 006-create-ml-predictions-table.yaml
│   │   │   ├── 007-insert-default-categories.yaml
│   │   │   ├── 008-insert-test-users.yaml
│   │   │   ├── 009-insert-test-transactions.yaml
│   │   │   ├── 010-insert-test-budgets.yaml
│   │   │   ├── 011-add-indexes.yaml
│   │   │   ├── 012-add-cascade-rules.yaml
│   │   │   ├── 013-add-check-constraints.yaml
│   │   │   ├── 014-create-audit-logs-table.yaml
│   │   │   ├── 015-add-indexes-audit-ml.yaml
│   │   │   └── 016-add-triggers-functions.yaml
│   │   └── db.changelog-master.yaml
│   ├── docker/
│   │   ├── Dockerfile
│   │   └── docker-compose.yml
│   ├── docs/                             # Backend-specific docs
│   │   ├── API.md
│   │   ├── ARCHITECTURE.md
│   │   ├── SETUP.md
│   │   └── TESTING.MD
│   ├── gradle/
│   │   ├── wrapper/
│   │   │   └── gradle-wrapper.properties
│   │   └── libs.versions.toml
│   ├── postman/
│   │   ├── FinanceAI.postman_collection.json
│   │   └── FinanceAI.postman_environment.json
│   ├── scripts/
│   │   ├── docker-compose.yml
│   │   ├── run-tests.sh
│   │   └── start-dev.sh
│   ├── src/main/kotlin/com/finance/tracker/
│   │   ├── api/                          # REST controllers
│   │   ├── application/                  # Business logic
│   │   ├── domain/                       # Domain models
│   │   ├── infrastructure/               # Infrastructure layer
│   │   └── FinanceTrackerApplication.kt
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   ├── application-dev.yml
│   │   └── application-prod.yml
│   ├── src/test/
│   │   └── kotlin/com/finance/tracker/
│   │       ├── api/
│   │       ├── application/
│   │       ├── domain/
│   │       └── infrastructure/
│   ├── .gitignore
│   ├── build.gradle.kts
│   ├── gradle.properties
│   ├── gradlew
│   ├── gradlew.bat
│   ├── local.properties
│   └── settings.gradle.kts
│
├── ml-service/                           # FastAPI ML Service
│   ├── config/
│   │   ├── __init__.py
│   │   ├── logging_config.py
│   │   ├── model_config.yaml
│   │   └── settings.py
│   ├── deployment/
│   │   ├── docker/
│   │   │   ├── Dockerfile.prod
│   │   │   └── docker-compose.prod.yml
│   │   ├── kubernetes/
│   │   │   ├── configmap.yaml
│   │   │   ├── deployment.yaml
│   │   │   └── service.yaml
│   │   └── terraform/
│   │       ├── main.tf
│   │       └── variables.tf
│   ├── docs/                             # ML service docs
│   │   ├── API.md
│   │   ├── DEPLOYMENT.md
│   │   ├── MODELS.md
│   │   ├── MONITORING.md
│   │   └── SETUP.md
│   ├── notebooks/
│   │   ├── 01_exploratory_data_analysis.ipynb
│   │   ├── 02_feature_engineering.ipynb
│   │   ├── 03_model_training.ipynb
│   │   ├── 04_model_evaluation.ipynb
│   │   └── 05_hyperparameter_tuning.ipynb
│   ├── scripts/
│   │   ├── data_preparation.py
│   │   ├── deploy_model.py
│   │   ├── evaluate_model.py
│   │   ├── export_model.py
│   │   ├── run_batch_predictions.py
│   │   └── train_model.py
│   ├── src/
│   │   ├── api/
│   │   │   ├── middleware/
│   │   │   ├── routes/
│   │   │   ├── schemas/
│   │   │   ├── __init__.py
│   │   │   ├── dependencies.py
│   │   │   └── main.py
│   │   ├── data/
│   │   │   ├── feature_engineering/
│   │   │   ├── loaders/
│   │   │   ├── pipelines/
│   │   │   ├── preprocessing/
│   │   │   └── __init__.py
│   │   ├── database/
│   │   │   ├── models/
│   │   │   ├── repositories/
│   │   │   ├── __init__.py
│   │   │   └── connection.py
│   │   ├── inference/
│   │   │   ├── __init__.py
│   │   │   ├── batch_predictor.py
│   │   │   ├── model_loader.py
│   │   │   ├── online_predictor.py
│   │   │   └── predictor.py
│   │   ├── models/
│   │   │   ├── __init__.py
│   │   │   ├── base_model.py
│   │   │   ├── prediction_model.py
│   │   │   ├── training_pipeline.py
│   │   │   └── utils/
│   │   ├── monitoring/
│   │   │   ├── __init__.py
│   │   │   ├── metrics.py
│   │   │   ├── logger.py
│   │   │   ├── tracer.py
│   │   │   ├── health_check.py
│   │   │   ├── prometheus_exporter.py
│   │   │   └── dashboard.py
│   │   ├── services/
│   │   │   ├── __init__.py
│   │   │   ├── prediction_service.py
│   │   │   ├── model_management_service.py
│   │   │   ├── data_processing_service.py
│   │   │   ├── notification_service.py
│   │   │   ├── cache_service.py
│   │   │   ├── validation_service.py
│   │   │   └── audit_service.py
│   │   ├── training/
│   │   │   ├── __init__.py
│   │   │   ├── trainer.py
│   │   │   ├── cross_validator.py
│   │   │   ├── hyperparameter_optimizer.py
│   │   │   ├── model_evaluator.py
│   │   │   ├── feature_selector.py
│   │   │   └── experiment_tracker.py
│   │   ├── utils/
│   │   │   ├── __init__.py
│   │   │   ├── helpers.py
│   │   │   ├── validators.py
│   │   │   ├── transformers.py
│   │   │   ├── encoders.py
│   │   │   ├── normalizers.py
│   │   │   ├── imputers.py
│   │   │   └── pipeline_builder.py
│   │   └── __init__.py
│   ├── tests/
│   │   ├── e2e/
│   │   ├── integration/
│   │   ├── unit/
│   │   ├── __init__.py
│   │   └── conftest.py
│   ├── .gitignore
│   ├── CONFIGGUIDE.md
│   ├── Dockerfile
│   ├── README.md
│   ├── docker-compose.yml
│   ├── pyproject.toml
│   ├── requirements-dev.txt
│   ├── requirements.txt
│   └── setup.py
│
├── mobile-app/                           # Flutter Mobile Application
│   ├── android/
│   │   ├── app/src/main/java/io/flutter/plugins/
│   │   │   └── GeneratedPluginRegistrant.java
│   │   └── local.properties
│   ├── assets/translations/
│   │   ├── en.json
│   │   └── es.json
│   ├── docs/                             # Mobile app docs
│   │   ├── ARCHITECTURE.md
│   │   ├── DEPLOYMENT.md
│   │   ├── SETUP.md
│   │   └── TESTING.md
│   ├── ios/
│   │   ├── Flutter/
│   │   │   ├── AppFrameworkInfo.plist
│   │   │   └── flutter_export_environment.sh
│   │   └── Runner/
│   │       ├── AppDelegate.swift
│   │       └── Info.plist
│   ├── lib/
│   │   ├── app/
│   │   │   ├── app.dart
│   │   │   ├── app_bloc_observer.dart
│   │   │   ├── di/
│   │   │   ├── router/
│   │   │   ├── theme/
│   │   │   └── view/
│   │   ├── common/widgets/
│   │   │   └── custom_app_bar.dart
│   │   ├── core/
│   │   │   ├── constants/
│   │   │   ├── error/
│   │   │   ├── network/
│   │   │   ├── utils/
│   │   │   ├── usecases/
│   │   │   ├── failure.dart
│   │   │   └── either.dart
│   │   ├── data/
│   │   │   ├── datasources/
│   │   │   ├── models/
│   │   │   ├── repositories/
│   │   │   └── mappers/
│   │   ├── domain/
│   │   │   ├── entities/
│   │   │   ├── repositories/
│   │   │   └── usecases/
│   │   ├── injection/
│   │   │   ├── injection.config.dart
│   │   │   ├── injection.dart
│   │   │   ├── injection.iconfig.dart
│   │   │   └── modules/
│   │   ├── presentation/
│   │   │   ├── blocs/
│   │   │   ├── pages/
│   │   │   ├── widgets/
│   │   │   └── screens/
│   │   ├── services/
│   │   │   ├── api_service.dart
│   │   │   ├── auth_service.dart
│   │   │   ├── cache_service.dart
│   │   │   ├── notification_service.dart
│   │   │   ├── storage_service.dart
│   │   │   ├── biometric_service.dart
│   │   │   ├── location_service.dart
│   │   │   ├── analytics_service.dart
│   │   │   └── logging_service.dart
│   │   ├── widgets/
│   │   │   └── loading_indicator.dart
│   │   └── main.dart
│   ├── scripts/
│   │   ├── build_release.sh
│   │   ├── generate_models.sh
│   │   └── run_tests.sh
│   ├── test/
│   │   ├── fixtures/
│   │   ├── integration/
│   │   ├── unit/
│   │   ├── widget/
│   │   ├── test_config.dart
│   │   ├── test_freezed.dart
│   │   ├── test_freezed.freezed.dart
│   │   └── test_freezed.g.dart
│   ├── web/
│   │   ├── index.html
│   │   └── manifest.json
│   ├── .gitignore
│   ├── QUICK_REFERENCE.md
│   ├── README.md
│   ├── analysis_options.yaml
│   ├── pubspec.lock
│   └── pubspec.yaml
│
└── kubernetes/                           # Kubernetes deployment configs
    ├── configmap.yaml
    ├── deployment.yaml
    ├── service.yaml
    └── ingress.yaml
```

## 🔄 Integration Points

### Service Communication Flow:
```
Mobile App ←→ Backend API ←→ ML Service
     ↓              ↓              ↓
   Flutter      Spring Boot     FastAPI
     ↓              ↓              ↓
   REST API    PostgreSQL DB    PostgreSQL DB
     ↓              ↓              ↓
   JWT Auth     Redis Cache     Redis Cache
```

### Shared Resources:
- **Database**: Single PostgreSQL instance with separate schemas
- **Cache**: Shared Redis instance with namespace separation
- **Configuration**: Unified `.env` file controlling all services
- **Networking**: Docker network enabling service discovery

### Data Flow:
1. **Mobile App** → Sends transactions via REST API
2. **Backend** → Processes business logic, stores in PostgreSQL
3. **ML Service** → Receives data, generates predictions, stores results
4. **Cache Layer** → Redis caches frequent queries for performance
5. **Monitoring** → All services expose metrics to Prometheus

This structure represents a fully integrated, production-ready finance tracking platform combining all three components into a cohesive system.