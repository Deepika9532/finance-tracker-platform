# Finance Tracker Architecture Documentation

## System Overview

Finance Tracker is a full-stack personal finance management application built with modern web technologies. The system follows a client-server architecture with a RESTful API backend and a responsive web frontend.

## Technology Stack

### Backend
- **Runtime**: Node.js (v18+)
- **Framework**: Express.js
- **Database**: PostgreSQL 15
- **ORM**: Prisma
- **Authentication**: JWT (jsonwebtoken)
- **Validation**: Zod
- **Testing**: Jest, Supertest
- **API Documentation**: Swagger/OpenAPI

### Frontend
- **Framework**: React 18
- **Build Tool**: Vite
- **State Management**: Redux Toolkit
- **Routing**: React Router v6
- **UI Library**: Tailwind CSS
- **Charts**: Recharts
- **Forms**: React Hook Form
- **API Client**: Axios
- **Testing**: Vitest, React Testing Library

### Infrastructure
- **Hosting**: AWS/Vercel
- **Database Hosting**: AWS RDS
- **File Storage**: AWS S3
- **CDN**: CloudFront
- **CI/CD**: GitHub Actions
- **Monitoring**: Sentry, DataDog

## Architecture Patterns

### Backend Architecture

```
┌─────────────────────────────────────────────┐
│              Client Layer                    │
│         (Web App, Mobile App)                │
└─────────────────┬───────────────────────────┘
                  │ HTTPS
┌─────────────────▼───────────────────────────┐
│           API Gateway / Load Balancer        │
└─────────────────┬───────────────────────────┘
                  │
┌─────────────────▼───────────────────────────┐
│          Express.js Application              │
│  ┌────────────────────────────────────────┐ │
│  │      Middleware Layer                  │ │
│  │  - CORS                                │ │
│  │  - Authentication (JWT)                │ │
│  │  - Request Validation                  │ │
│  │  - Rate Limiting                       │ │
│  │  - Error Handling                      │ │
│  └────────────────────────────────────────┘ │
│  ┌────────────────────────────────────────┐ │
│  │      Controller Layer                  │ │
│  │  - Route Handlers                      │ │
│  │  - Request/Response Processing         │ │
│  └────────────────────────────────────────┘ │
│  ┌────────────────────────────────────────┐ │
│  │      Service Layer                     │ │
│  │  - Business Logic                      │ │
│  │  - Data Validation                     │ │
│  │  - Transaction Management              │ │
│  └────────────────────────────────────────┘ │
│  ┌────────────────────────────────────────┐ │
│  │      Repository Layer                  │ │
│  │  - Database Queries (Prisma)           │ │
│  │  - Data Access Logic                   │ │
│  └────────────────────────────────────────┘ │
└─────────────────┬───────────────────────────┘
                  │
┌─────────────────▼───────────────────────────┐
│         PostgreSQL Database                  │
└──────────────────────────────────────────────┘
```

### Frontend Architecture

```
┌─────────────────────────────────────────────┐
│              Components                      │
│  ┌────────────────────────────────────────┐ │
│  │      Pages                             │ │
│  │  - Dashboard                           │ │
│  │  - Transactions                        │ │
│  │  - Budgets                             │ │
│  │  - Analytics                           │ │
│  └────────────────────────────────────────┘ │
│  ┌────────────────────────────────────────┐ │
│  │      Features                          │ │
│  │  - TransactionList                     │ │
│  │  - BudgetTracker                       │ │
│  │  - ExpenseChart                        │ │
│  └────────────────────────────────────────┘ │
│  ┌────────────────────────────────────────┐ │
│  │      UI Components                     │ │
│  │  - Button, Input, Modal, etc.          │ │
│  └────────────────────────────────────────┘ │
└─────────────────┬───────────────────────────┘
                  │
┌─────────────────▼───────────────────────────┐
│         State Management (Redux)             │
│  - Auth Slice                                │
│  - Transactions Slice                        │
│  - Budgets Slice                             │
│  - Analytics Slice                           │
└─────────────────┬───────────────────────────┘
                  │
┌─────────────────▼───────────────────────────┐
│         API Layer (Axios)                    │
│  - HTTP Client                               │
│  - Request/Response Interceptors             │
│  - Error Handling                            │
└─────────────────┬───────────────────────────┘
                  │
┌─────────────────▼───────────────────────────┐
│            Backend API                       │
└──────────────────────────────────────────────┘
```

## Database Schema

### Core Tables

**users**
- id (UUID, PK)
- email (VARCHAR, UNIQUE)
- password_hash (VARCHAR)
- name (VARCHAR)
- created_at (TIMESTAMP)
- updated_at (TIMESTAMP)

**accounts**
- id (UUID, PK)
- user_id (UUID, FK -> users.id)
- name (VARCHAR)
- type (ENUM: checking, savings, credit, investment)
- balance (DECIMAL)
- currency (VARCHAR)
- created_at (TIMESTAMP)
- updated_at (TIMESTAMP)

**transactions**
- id (UUID, PK)
- account_id (UUID, FK -> accounts.id)
- amount (DECIMAL)
- type (ENUM: income, expense)
- category (VARCHAR)
- description (TEXT)
- date (TIMESTAMP)
- created_at (TIMESTAMP)
- updated_at (TIMESTAMP)

**budgets**
- id (UUID, PK)
- user_id (UUID, FK -> users.id)
- category (VARCHAR)
- amount (DECIMAL)
- period (ENUM: weekly, monthly, yearly)
- start_date (DATE)
- end_date (DATE)
- created_at (TIMESTAMP)
- updated_at (TIMESTAMP)

**categories**
- id (UUID, PK)
- user_id (UUID, FK -> users.id)
- name (VARCHAR)
- type (ENUM: income, expense)
- icon (VARCHAR)
- color (VARCHAR)
- created_at (TIMESTAMP)

### Relationships
- One User has Many Accounts
- One Account has Many Transactions
- One User has Many Budgets
- One User has Many Categories

## Security Architecture

### Authentication Flow
1. User submits credentials to `/api/auth/login`
2. Server validates credentials against database
3. Server generates JWT token with user payload
4. Token sent to client and stored in memory/localStorage
5. Client includes token in Authorization header for protected routes
6. Server validates token using middleware on each request

### Security Measures
- **Password Security**: bcrypt hashing (12 rounds)
- **JWT Tokens**: Short-lived access tokens (15 min), long-lived refresh tokens (7 days)
- **Rate Limiting**: Prevents brute force attacks
- **Input Validation**: Zod schemas validate all inputs
- **SQL Injection Prevention**: Prisma ORM with parameterized queries
- **XSS Prevention**: Content Security Policy headers
- **CORS**: Configured for specific origins only
- **HTTPS Only**: All production traffic encrypted

## Data Flow Examples

### Creating a Transaction

```
1. User fills out transaction form in UI
   ↓
2. Frontend validates input with React Hook Form
   ↓
3. Redux action dispatched with form data
   ↓
4. Axios POST request to /api/transactions
   ↓
5. Express middleware validates JWT token
   ↓
6. Controller receives request, extracts data
   ↓
7. Service layer validates business rules
   ↓
8. Repository creates transaction via Prisma
   ↓
9. Database updates transactions and account balance
   ↓
10. Response flows back through layers
   ↓
11. Redux state updated with new transaction
   ↓
12. UI re-renders with updated data
```

## Scalability Considerations

### Current Design
- **Vertical Scaling**: Single server instance
- **Database**: Single PostgreSQL instance with connection pooling
- **Caching**: None (all queries hit database)

### Future Improvements
- **Horizontal Scaling**: Load balancer with multiple app instances
- **Database**: Read replicas for analytics queries
- **Caching**: Redis for frequently accessed data
- **Queue System**: Bull/BullMQ for background jobs
- **Microservices**: Split analytics into separate service

## API Design Principles

1. **RESTful conventions**: Standard HTTP methods and status codes
2. **Resource-oriented URLs**: `/api/resource/:id`
3. **Versioning**: URL-based versioning (`/v1/`)
4. **Consistent naming**: camelCase for JSON, kebab-case for URLs
5. **Pagination**: Cursor or offset-based for list endpoints
6. **Filtering**: Query parameters for filtering and sorting
7. **Error handling**: Consistent error response format
8. **HATEOAS**: Links to related resources where applicable

## Error Handling Strategy

### Backend
- Custom error classes for different error types
- Global error handler middleware
- Structured error responses with codes and messages
- Error logging to monitoring service
- Different error details for dev vs production

### Frontend
- Axios interceptors for global error handling
- Toast notifications for user-facing errors
- Error boundaries for React component errors
- Retry logic for transient failures
- Fallback UI for critical errors

## Testing Strategy

### Backend Testing
- **Unit Tests**: Service and utility functions (Jest)
- **Integration Tests**: API endpoints (Supertest)
- **Database Tests**: Repository layer with test database
- **Coverage Target**: 80% code coverage

### Frontend Testing
- **Unit Tests**: Utility functions and hooks (Vitest)
- **Component Tests**: UI components (React Testing Library)
- **Integration Tests**: Feature workflows
- **E2E Tests**: Critical user paths (Playwright)
- **Coverage Target**: 70% code coverage

## Deployment Architecture

### Development
```
Local Machine → Git Push → GitHub → GitHub Actions CI
```

### Staging
```
GitHub → Build → Deploy to Staging Server → Automated Tests
```

### Production
```
GitHub (main branch) → CI/CD Pipeline → Build → Deploy to Production → Health Checks
```

## Monitoring and Logging

### Application Monitoring
- **Error Tracking**: Sentry for error reporting
- **Performance**: DataDog for APM
- **Uptime**: Pingdom for health checks
- **Logs**: Centralized logging with CloudWatch

### Metrics Tracked
- Request latency (p50, p95, p99)
- Error rates by endpoint
- Database query performance
- User authentication success/failure
- API usage by endpoint

## Future Enhancements

1. **Real-time Updates**: WebSocket integration for live balance updates
2. **Mobile Apps**: React Native iOS/Android apps
3. **Bank Integration**: Plaid API for automatic transaction sync
4. **Machine Learning**: Transaction categorization and spending predictions
5. **Multi-currency**: Support for multiple currencies with exchange rates
6. **Collaborative**: Shared accounts and budgets for families
7. **Export/Import**: CSV/PDF export of transaction history
8. **Notifications**: Email/SMS alerts for budget thresholds