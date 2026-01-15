# Finance Tracker Setup Guide

## Prerequisites

Before you begin, ensure you have the following installed:

- **Node.js** (v18 or higher) - [Download](https://nodejs.org/)
- **npm** or **yarn** (comes with Node.js)
- **PostgreSQL** (v15 or higher) - [Download](https://www.postgresql.org/download/)
- **Git** - [Download](https://git-scm.com/)

## Project Structure

```
finance-tracker/
├── backend/
│   ├── src/
│   │   ├── controllers/
│   │   ├── services/
│   │   ├── repositories/
│   │   ├── middleware/
│   │   ├── routes/
│   │   ├── utils/
│   │   └── index.js
│   ├── prisma/
│   │   └── schema.prisma
│   ├── tests/
│   ├── .env.example
│   ├── package.json
│   └── README.md
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── store/
│   │   ├── services/
│   │   ├── utils/
│   │   └── App.jsx
│   ├── public/
│   ├── .env.example
│   ├── package.json
│   └── README.md
└── docs/
    ├── API.md
    ├── ARCHITECTURE.md
    └── SETUP.md
```

## Backend Setup

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/finance-tracker.git
cd finance-tracker
```

### 2. Install Backend Dependencies

```bash
cd backend
npm install
```

### 3. Configure Environment Variables

Create a `.env` file in the backend directory:

```bash
cp .env.example .env
```

Edit `.env` with your configuration:

```env
# Server
NODE_ENV=development
PORT=3000
API_URL=http://localhost:3000

# Database
DATABASE_URL="postgresql://username:password@localhost:5432/finance_tracker?schema=public"

# JWT
JWT_SECRET=your-super-secret-jwt-key-change-this-in-production
JWT_EXPIRES_IN=15m
JWT_REFRESH_EXPIRES_IN=7d

# CORS
CORS_ORIGIN=http://localhost:5173

# Rate Limiting
RATE_LIMIT_WINDOW_MS=60000
RATE_LIMIT_MAX_REQUESTS=100
```

### 4. Set Up PostgreSQL Database

#### Create Database

```bash
# Login to PostgreSQL
psql -U postgres

# Create database
CREATE DATABASE finance_tracker;

# Create user (optional)
CREATE USER finance_user WITH PASSWORD 'your_password';

# Grant privileges
GRANT ALL PRIVILEGES ON DATABASE finance_tracker TO finance_user;

# Exit
\q
```

### 5. Run Database Migrations

```bash
# Generate Prisma Client
npx prisma generate

# Run migrations
npx prisma migrate dev --name init

# (Optional) Seed database with sample data
npx prisma db seed
```

### 6. Start Backend Server

```bash
# Development mode (with hot reload)
npm run dev

# Production mode
npm start
```

The backend server should now be running at `http://localhost:3000`

### 7. Verify Backend Setup

```bash
# Test the health endpoint
curl http://localhost:3000/api/health

# Expected response:
# {"status":"ok","timestamp":"2024-01-15T10:30:00.000Z"}
```

## Frontend Setup

### 1. Install Frontend Dependencies

```bash
cd ../frontend
npm install
```

### 2. Configure Environment Variables

Create a `.env` file in the frontend directory:

```bash
cp .env.example .env
```

Edit `.env` with your configuration:

```env
VITE_API_URL=http://localhost:3000/api
VITE_APP_NAME=Finance Tracker
VITE_APP_VERSION=1.0.0
```

### 3. Start Frontend Development Server

```bash
# Development mode (with hot reload)
npm run dev

# The app will open at http://localhost:5173
```

### 4. Build for Production

```bash
# Create production build
npm run build

# Preview production build
npm run preview
```

## Database Management

### View Database

```bash
# Open Prisma Studio (GUI for database)
cd backend
npx prisma studio
```

### Reset Database

```bash
# Warning: This will delete all data!
npx prisma migrate reset
```

### Create New Migration

```bash
# After modifying schema.prisma
npx prisma migrate dev --name your_migration_name
```

## Running Tests

### Backend Tests

```bash
cd backend

# Run all tests
npm test

# Run tests with coverage
npm run test:coverage

# Run tests in watch mode
npm run test:watch
```

### Frontend Tests

```bash
cd frontend

# Run all tests
npm test

# Run tests with coverage
npm run test:coverage

# Run tests in watch mode
npm run test:watch
```

## Common Issues and Solutions

### Issue: Database Connection Failed

**Solution:**
1. Verify PostgreSQL is running: `sudo service postgresql status`
2. Check DATABASE_URL in `.env` is correct
3. Ensure database exists: `psql -U postgres -l`
4. Verify user has correct permissions

### Issue: Port Already in Use

**Solution:**
```bash
# Find process using the port
lsof -i :3000

# Kill the process
kill -9 <PID>

# Or use a different port in .env
PORT=3001
```

### Issue: Prisma Client Not Generated

**Solution:**
```bash
cd backend
npx prisma generate
```

### Issue: CORS Error in Frontend

**Solution:**
1. Verify CORS_ORIGIN in backend `.env` matches frontend URL
2. Check that backend is running
3. Clear browser cache

### Issue: JWT Token Invalid

**Solution:**
1. Verify JWT_SECRET is set in backend `.env`
2. Check token hasn't expired
3. Logout and login again to get fresh token

## Development Workflow

### 1. Create a New Feature Branch

```bash
git checkout -b feature/your-feature-name
```

### 2. Make Your Changes

```bash
# Edit code
# Run tests
npm test

# Check code style
npm run lint
```

### 3. Commit and Push

```bash
git add .
git commit -m "Add your feature description"
git push origin feature/your-feature-name
```

### 4. Create Pull Request

Go to GitHub and create a pull request from your feature branch to main.

## Environment-Specific Setup

### Development Environment

Already covered in the main setup above.

### Staging Environment

```bash
# Set NODE_ENV to staging
NODE_ENV=staging

# Use staging database
DATABASE_URL="postgresql://user:pass@staging-db.example.com:5432/finance_tracker"

# Update CORS for staging domain
CORS_ORIGIN=https://staging.finance-tracker.com
```

### Production Environment

```bash
# Set NODE_ENV to production
NODE_ENV=production

# Use production database (with SSL)
DATABASE_URL="postgresql://user:pass@prod-db.example.com:5432/finance_tracker?sslmode=require"

# Update CORS for production domain
CORS_ORIGIN=https://finance-tracker.com

# Use strong JWT secret
JWT_SECRET=<generate-strong-random-secret>

# Enable additional security
ENABLE_HELMET=true
TRUST_PROXY=true
```

## Docker Setup (Optional)

### Build and Run with Docker Compose

```bash
# Build and start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down

# Rebuild after changes
docker-compose up -d --build
```

### docker-compose.yml

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: finance_tracker
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  backend:
    build: ./backend
    ports:
      - "3000:3000"
    environment:
      DATABASE_URL: postgresql://postgres:postgres@postgres:5432/finance_tracker
      JWT_SECRET: your-secret-key
    depends_on:
      - postgres

  frontend:
    build: ./frontend
    ports:
      - "5173:5173"
    environment:
      VITE_API_URL: http://localhost:3000/api
    depends_on:
      - backend

volumes:
  postgres_data:
```

## API Documentation

Once the backend is running, you can access the interactive API documentation:

**Swagger UI**: http://localhost:3000/api-docs

## Additional Resources

- [Node.js Documentation](https://nodejs.org/docs/)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Prisma Documentation](https://www.prisma.io/docs/)
- [React Documentation](https://react.dev/)
- [Express.js Documentation](https://expressjs.com/)

## Getting Help

If you encounter issues:

1. Check the [Issues](https://github.com/yourusername/finance-tracker/issues) page
2. Review the [API Documentation](./API.md)
3. Check the [Architecture Documentation](./ARCHITECTURE.md)
4. Join our Discord community
5. Email support: support@finance-tracker.com

## Next Steps

After completing the setup:

1. **Explore the Application**: Navigate through the UI to understand features
2. **Read the API Docs**: Familiarize yourself with available endpoints
3. **Review the Architecture**: Understand the system design
4. **Start Development**: Pick an issue or feature to work on
5. **Write Tests**: Ensure your code is well-tested
6. **Submit Pull Requests**: Contribute back to the project

Happy coding! 🚀