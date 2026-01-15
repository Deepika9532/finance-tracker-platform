# Finance Tracker Backend

A comprehensive personal finance management system built with Spring Boot and Kotlin.

## Features

- 🔐 **Authentication & Authorization**: JWT-based authentication with refresh tokens
- 💰 **Transaction Management**: Track income, expenses, and transfers
- 📊 **Budget Tracking**: Set and monitor budgets by category
- 📈 **Analytics & Reports**: Financial insights and spending patterns
- 🤖 **ML Predictions**: Smart spending predictions and anomaly detection
- 📱 **Real-time Updates**: WebSocket support for live notifications
- 🔄 **Data Import/Export**: CSV and Excel support
- 📧 **Email Notifications**: Budget alerts and transaction confirmations

## Technology Stack

- **Language**: Kotlin 1.9
- **Framework**: Spring Boot 3.2
- **Database**: PostgreSQL
- **Cache**: Redis
- **Security**: Spring Security + JWT
- **API Documentation**: OpenAPI 3.0 (Swagger)
- **Migration**: Liquibase
- **Testing**: JUnit 5, MockK, TestContainers
- **Build Tool**: Gradle

## Getting Started

### Prerequisites

- JDK 17+
- Docker & Docker Compose
- PostgreSQL 15+
- Redis 7+

### Installation

1. Clone the repository:
```bash
git clone https://github.com/yourusername/finance-tracker-backend.git
cd finance-tracker-backend