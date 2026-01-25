# Backend Folder Structure

## Root Level
```
backend/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradle/
├── src/
│   ├── main/
│   │   ├── kotlin/
│   │   │   └── com/
│   │   │       └── finance/
│   │   │           └── tracker/
│   │   │               ├── FinanceTrackerApplication.kt
│   │   │               ├── api/
│   │   │               ├── application/
│   │   │               ├── core/
│   │   │               ├── domain/
│   │   │               └── infrastructure/
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── static/
│   │       └── templates/
│   └── test/
│       └── kotlin/
│           └── com/
│               └── finance/
│                   └── tracker/
├── .gitignore
└── README.md
```

## API Layer (`src/main/kotlin/com/finance/tracker/api`)
```
api/
├── controllers/            # REST API controllers
│   ├── AuthController.kt
│   ├── UserController.kt
│   ├── TransactionController.kt
│   ├── BudgetController.kt
│   └── AnalyticsController.kt
├── dto/                    # Data Transfer Objects
│   ├── request/
│   │   ├── LoginRequest.kt
│   │   ├── RegisterRequest.kt
│   │   └── TransactionRequest.kt
│   └── response/
│       ├── UserResponse.kt
│       └── BudgetResponse.kt
├── mapper/                 # DTO to Domain model mappers
│   ├── UserMapper.kt
│   └── TransactionMapper.kt
├── validation/             # Custom validators
│   └── PasswordValidator.kt
├── handlers/               # Global exception handlers
│   └── GlobalExceptionHandler.kt
└── config/                 # API-level configuration
    └── WebConfig.kt
```

## Application Layer (`src/main/kotlin/com/finance/tracker/application`)
```
application/
├── service/                # Application services (business logic)
│   ├── AuthService.kt
│   ├── UserService.kt
│   ├── TransactionService.kt
│   └── BudgetService.kt
└── usecase/                # Use case interactors
    ├── CreateTransactionUseCase.kt
    └── GetUserBudgetsUseCase.kt
```

## Domain Layer (`src/main/kotlin/com/finance/tracker/domain`)
```
domain/
├── model/                  # Domain models (entities)
│   ├── User.kt
│   ├── Transaction.kt
│   ├── Budget.kt
│   ├── Category.kt
│   └── Account.kt
├── repository/             # Repository interfaces
│   ├── UserRepository.kt
│   ├── TransactionRepository.kt
│   └── BudgetRepository.kt
└── event/                  # Domain events
    └── TransactionCreatedEvent.kt
```

## Infrastructure Layer (`src/main/kotlin/com/finance/tracker/infrastructure`)
```
infrastructure/
├── repository/             # Repository implementations
│   ├── JpaUserRepository.kt
│   └── JpaTransactionRepository.kt
├── config/                 # Infrastructure configuration
│   ├── DatabaseConfig.kt
│   ├── SecurityConfig.kt
│   └── CacheConfig.kt
├── security/               # Security implementation
│   ├── jwt/
│   │   ├── JwtProvider.kt
│   │   └── JwtAuthFilter.kt
│   └── service/
│       └── UserDetailsServiceImpl.kt
└── db/
    └── migration/          # Database migrations (Flyway/Liquibase)
        └── V1__Initial_schema.sql
```
