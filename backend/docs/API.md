# Finance Tracker API Documentation

## Overview

The Finance Tracker API provides a comprehensive set of endpoints for managing personal finances, including transactions, budgets, accounts, and analytics. All endpoints require JWT authentication unless otherwise specified.

**Base URL**: `https://api.finance-tracker.com/v1`

## Authentication

All authenticated endpoints require a JWT token in the Authorization header:
```
Authorization: Bearer <your_jwt_token>
```

### Register
Creates a new user account.

```http
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "securePassword123",
  "name": "John Doe"
}
```

**Response (201 Created)**
```json
{
  "user": {
    "id": "user_123",
    "email": "user@example.com",
    "name": "John Doe",
    "createdAt": "2024-01-15T10:30:00Z"
  },
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### Login
Authenticates an existing user.

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "securePassword123"
}
```

**Response (200 OK)**
```json
{
  "user": {
    "id": "user_123",
    "email": "user@example.com",
    "name": "John Doe"
  },
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

## Accounts

### List Accounts
Retrieves all accounts for the authenticated user.

```http
GET /api/accounts
Authorization: Bearer <token>
```

**Response (200 OK)**
```json
{
  "accounts": [
    {
      "id": "acc_123",
      "name": "Checking Account",
      "type": "checking",
      "balance": 5420.50,
      "currency": "USD",
      "createdAt": "2024-01-10T08:00:00Z"
    }
  ]
}
```

### Create Account
Creates a new account.

```http
POST /api/accounts
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Savings Account",
  "type": "savings",
  "balance": 10000.00,
  "currency": "USD"
}
```

**Response (201 Created)**
```json
{
  "id": "acc_124",
  "name": "Savings Account",
  "type": "savings",
  "balance": 10000.00,
  "currency": "USD",
  "createdAt": "2024-01-15T10:45:00Z"
}
```

### Update Account
Updates an existing account.

```http
PUT /api/accounts/:id
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Primary Savings",
  "type": "savings"
}
```

### Delete Account
Deletes an account.

```http
DELETE /api/accounts/:id
Authorization: Bearer <token>
```

**Response (204 No Content)**

## Transactions

### List Transactions
Retrieves transactions with optional filters.

```http
GET /api/transactions?accountId=acc_123&startDate=2024-01-01&endDate=2024-01-31&category=groceries
Authorization: Bearer <token>
```

**Query Parameters:**
- `accountId` (optional): Filter by account
- `startDate` (optional): Start date (ISO 8601)
- `endDate` (optional): End date (ISO 8601)
- `category` (optional): Filter by category
- `type` (optional): income or expense
- `page` (optional): Page number (default: 1)
- `limit` (optional): Items per page (default: 50)

**Response (200 OK)**
```json
{
  "transactions": [
    {
      "id": "txn_456",
      "accountId": "acc_123",
      "amount": -85.42,
      "type": "expense",
      "category": "groceries",
      "description": "Whole Foods Market",
      "date": "2024-01-15T14:30:00Z",
      "createdAt": "2024-01-15T14:31:00Z"
    }
  ],
  "pagination": {
    "page": 1,
    "limit": 50,
    "total": 142
  }
}
```

### Create Transaction
Creates a new transaction.

```http
POST /api/transactions
Authorization: Bearer <token>
Content-Type: application/json

{
  "accountId": "acc_123",
  "amount": -85.42,
  "type": "expense",
  "category": "groceries",
  "description": "Whole Foods Market",
  "date": "2024-01-15T14:30:00Z"
}
```

**Response (201 Created)**
```json
{
  "id": "txn_456",
  "accountId": "acc_123",
  "amount": -85.42,
  "type": "expense",
  "category": "groceries",
  "description": "Whole Foods Market",
  "date": "2024-01-15T14:30:00Z",
  "createdAt": "2024-01-15T14:31:00Z"
}
```

### Update Transaction
Updates an existing transaction.

```http
PUT /api/transactions/:id
Authorization: Bearer <token>
Content-Type: application/json

{
  "category": "dining",
  "description": "Restaurant - Corrected"
}
```

### Delete Transaction
Deletes a transaction.

```http
DELETE /api/transactions/:id
Authorization: Bearer <token>
```

**Response (204 No Content)**

## Budgets

### List Budgets
Retrieves all budgets for the authenticated user.

```http
GET /api/budgets
Authorization: Bearer <token>
```

**Response (200 OK)**
```json
{
  "budgets": [
    {
      "id": "bud_789",
      "category": "groceries",
      "amount": 500.00,
      "period": "monthly",
      "startDate": "2024-01-01",
      "spent": 342.18,
      "remaining": 157.82,
      "createdAt": "2024-01-01T00:00:00Z"
    }
  ]
}
```

### Create Budget
Creates a new budget.

```http
POST /api/budgets
Authorization: Bearer <token>
Content-Type: application/json

{
  "category": "entertainment",
  "amount": 200.00,
  "period": "monthly",
  "startDate": "2024-01-01"
}
```

**Response (201 Created)**
```json
{
  "id": "bud_790",
  "category": "entertainment",
  "amount": 200.00,
  "period": "monthly",
  "startDate": "2024-01-01",
  "spent": 0.00,
  "remaining": 200.00,
  "createdAt": "2024-01-15T11:00:00Z"
}
```

### Update Budget
Updates an existing budget.

```http
PUT /api/budgets/:id
Authorization: Bearer <token>
Content-Type: application/json

{
  "amount": 250.00
}
```

### Delete Budget
Deletes a budget.

```http
DELETE /api/budgets/:id
Authorization: Bearer <token>
```

**Response (204 No Content)**

## Analytics

### Get Summary
Retrieves financial summary for a specified period.

```http
GET /api/analytics/summary?startDate=2024-01-01&endDate=2024-01-31
Authorization: Bearer <token>
```

**Response (200 OK)**
```json
{
  "period": {
    "startDate": "2024-01-01",
    "endDate": "2024-01-31"
  },
  "income": 5000.00,
  "expenses": 3240.50,
  "netIncome": 1759.50,
  "savingsRate": 35.19,
  "categoryBreakdown": {
    "groceries": 342.18,
    "rent": 1500.00,
    "utilities": 150.00,
    "entertainment": 180.50
  }
}
```

### Get Spending Trends
Retrieves spending trends over time.

```http
GET /api/analytics/trends?period=monthly&months=6
Authorization: Bearer <token>
```

**Response (200 OK)**
```json
{
  "trends": [
    {
      "month": "2023-08",
      "income": 4800.00,
      "expenses": 3100.00,
      "netIncome": 1700.00
    },
    {
      "month": "2023-09",
      "income": 5000.00,
      "expenses": 3240.50,
      "netIncome": 1759.50
    }
  ]
}
```

## Error Responses

All error responses follow this format:

```json
{
  "error": {
    "code": "INVALID_REQUEST",
    "message": "The request body is invalid",
    "details": {
      "field": "email",
      "issue": "Invalid email format"
    }
  }
}
```

**Common Error Codes:**
- `400 Bad Request`: Invalid request data
- `401 Unauthorized`: Missing or invalid authentication token
- `403 Forbidden`: Insufficient permissions
- `404 Not Found`: Resource not found
- `409 Conflict`: Resource conflict (e.g., duplicate email)
- `500 Internal Server Error`: Server error

## Rate Limiting

The API implements rate limiting to ensure fair usage:
- **Standard users**: 100 requests per minute
- **Premium users**: 1000 requests per minute

Rate limit information is included in response headers:
```
X-RateLimit-Limit: 100
X-RateLimit-Remaining: 95
X-RateLimit-Reset: 1642251600
```