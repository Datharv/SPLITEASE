# SplitEase - Complete Setup Guide

## 📋 Prerequisites

Before you begin, ensure you have the following installed:

- **Java 17 or higher**: [Download](https://adoptium.net/)
- **Maven 3.6+**: [Download](https://maven.apache.org/download.cgi)
- **PostgreSQL 12+**: [Download](https://www.postgresql.org/download/)
- **Node.js 18+**: [Download](https://nodejs.org/)
- **Docker & Docker Compose** (optional): [Download](https://www.docker.com/products/docker-desktop)

## 🚀 Quick Start (Docker)

The fastest way to get started:

```bash
# Clone or navigate to the project
cd splitease

# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Access the application
# Frontend: http://localhost:3000
# Backend API: http://localhost:8080
```

That's it! The application is now running with all services configured.

## 🔧 Manual Setup

### Step 1: Database Setup

#### Option A: Using PostgreSQL CLI
```bash
# Create database
createdb splitease

# Or using psql
psql -U postgres
CREATE DATABASE splitease;
\q
```

#### Option B: Using pgAdmin
1. Open pgAdmin
2. Right-click on "Databases"
3. Select "Create" → "Database"
4. Name it "splitease"
5. Click "Save"

### Step 2: Backend Setup

```bash
cd backend

# Configure database connection
# Edit src/main/resources/application.yml
# Update these values:
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/splitease
    username: your_postgres_username
    password: your_postgres_password

jwt:
  secret: your-secure-256-bit-secret-key-here

# Install dependencies and build
mvn clean install

# Run the application
mvn spring-boot:run

# Or run the JAR directly
java -jar target/splitease-backend-1.0.0.jar
```

The backend will start on `http://localhost:8080`

#### Verify Backend is Running
```bash
# Health check
curl http://localhost:8080/api/health

# Should return: {"status":"UP"}
```

### Step 3: Frontend Setup

```bash
cd frontend

# Install dependencies
npm install

# Start development server
npm run dev

# Or build for production
npm run build
npm run preview
```

The frontend will start on `http://localhost:3000`

## 🧪 Testing the Application

### 1. Create Test Users

```bash
# User 1: Alice
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "email": "alice@test.com",
    "password": "password123",
    "fullName": "Alice Johnson"
  }'

# User 2: Bob
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "bob",
    "email": "bob@test.com",
    "password": "password123",
    "fullName": "Bob Smith"
  }'

# User 3: Charlie
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "charlie",
    "email": "charlie@test.com",
    "password": "password123",
    "fullName": "Charlie Brown"
  }'
```

### 2. Login and Get Token

```bash
# Login as Alice
TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usernameOrEmail":"alice","password":"password123"}' \
  | jq -r '.token')

echo "Token: $TOKEN"
```

### 3. Create a Group

```bash
curl -X POST http://localhost:8080/api/groups \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Roommates",
    "description": "Apartment expenses"
  }'
```

### 4. Add Members to Group

```bash
# Add Bob (userId: 2)
curl -X POST http://localhost:8080/api/groups/1/members \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 2,
    "role": "MEMBER"
  }'

# Add Charlie (userId: 3)
curl -X POST http://localhost:8080/api/groups/1/members \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 3,
    "role": "MEMBER"
  }'
```

### 5. Add Expenses

#### Equal Split Example
```bash
curl -X POST http://localhost:8080/api/expenses \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "groupId": 1,
    "description": "Groceries",
    "amount": 150.00,
    "paidById": 1,
    "splitType": "EQUAL",
    "splits": [
      {"userId": 1},
      {"userId": 2},
      {"userId": 3}
    ],
    "category": "Food"
  }'
```

#### Exact Split Example
```bash
curl -X POST http://localhost:8080/api/expenses \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "groupId": 1,
    "description": "Utilities",
    "amount": 200.00,
    "paidById": 2,
    "splitType": "EXACT",
    "splits": [
      {"userId": 1, "amount": 80.00},
      {"userId": 2, "amount": 70.00},
      {"userId": 3, "amount": 50.00}
    ],
    "category": "Utilities"
  }'
```

#### Percentage Split Example
```bash
curl -X POST http://localhost:8080/api/expenses \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "groupId": 1,
    "description": "Rent",
    "amount": 1500.00,
    "paidById": 3,
    "splitType": "PERCENTAGE",
    "splits": [
      {"userId": 1, "percentage": 40},
      {"userId": 2, "percentage": 35},
      {"userId": 3, "percentage": 25}
    ],
    "category": "Rent"
  }'
```

### 6. Check Balances

```bash
curl http://localhost:8080/api/balances/group/1 \
  -H "Authorization: Bearer $TOKEN" | jq
```

This will show:
- Each user's total paid and owed
- Net balance (positive = owed to them, negative = they owe)
- Simplified debts (optimized settlement suggestions)

### 7. Record a Settlement

```bash
curl -X POST http://localhost:8080/api/settlements \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "groupId": 1,
    "payerId": 2,
    "payeeId": 1,
    "amount": 50.00,
    "notes": "Paid via bank transfer"
  }'
```

## 🧪 Running Unit Tests

```bash
cd backend

# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=ExpenseServiceTest

# Run with coverage
mvn test jacoco:report
```

## 🐛 Troubleshooting

### Backend Issues

**Problem**: `Connection refused` to PostgreSQL
```bash
# Check if PostgreSQL is running
sudo systemctl status postgresql  # Linux
brew services list                # macOS

# Start PostgreSQL
sudo systemctl start postgresql   # Linux
brew services start postgresql    # macOS
```

**Problem**: `JWT token invalid`
- Ensure JWT secret is at least 256 bits (32 characters)
- Check token hasn't expired (default: 24 hours)
- Verify Authorization header format: `Bearer <token>`

**Problem**: `Port 8080 already in use`
```bash
# Find process using port 8080
lsof -i :8080          # macOS/Linux
netstat -ano | findstr :8080  # Windows

# Kill the process or change port in application.yml
```

### Frontend Issues

**Problem**: `Cannot connect to backend`
- Verify backend is running on port 8080
- Check proxy configuration in `vite.config.js`
- Ensure CORS is enabled in backend

**Problem**: `npm install fails`
```bash
# Clear npm cache
npm cache clean --force

# Delete node_modules and reinstall
rm -rf node_modules package-lock.json
npm install
```

### Database Issues

**Problem**: `Database "splitease" does not exist`
```bash
# Create database
createdb splitease

# Or using psql
psql -U postgres -c "CREATE DATABASE splitease;"
```

**Problem**: `Authentication failed for user`
- Check username/password in `application.yml`
- Verify PostgreSQL user has proper permissions
- Try connecting with psql to verify credentials

## 📊 Database Schema Verification

```sql
-- Connect to database
psql -U postgres -d splitease

-- List all tables
\dt

-- View table structure
\d users
\d groups
\d expenses
\d expense_splits
\d settlements

-- Sample queries
SELECT * FROM users;
SELECT * FROM groups;
SELECT * FROM expenses;
```

## 🔐 Security Checklist for Production

- [ ] Change JWT secret to a strong random value
- [ ] Use environment variables for sensitive data
- [ ] Enable HTTPS
- [ ] Set up proper CORS origins
- [ ] Configure database connection pooling
- [ ] Enable rate limiting
- [ ] Set up monitoring and logging
- [ ] Use strong database passwords
- [ ] Enable database SSL connections
- [ ] Set up regular backups

## 📈 Performance Optimization

### Database
```sql
-- Add indexes for better query performance
CREATE INDEX idx_expense_group_date ON expenses(group_id, expense_date);
CREATE INDEX idx_split_user_expense ON expense_splits(user_id, expense_id);
```

### Backend
- Enable Spring Boot Actuator for monitoring
- Configure connection pool size based on load
- Add caching for frequently accessed data

### Frontend
- Enable production build optimizations
- Use lazy loading for routes
- Implement pagination for large lists

## 🎯 Next Steps

1. **Explore the UI**: Open http://localhost:3000 and create groups/expenses
2. **Test the API**: Use the provided curl commands or Postman
3. **Review the Code**: Check out the well-documented source code
4. **Customize**: Modify entities, add features, or change UI
5. **Deploy**: Follow deployment guides for your platform

## 📚 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [React Documentation](https://react.dev/)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [JWT Best Practices](https://tools.ietf.org/html/rfc8725)

## 💬 Support

If you encounter issues:
1. Check the troubleshooting section above
2. Review application logs
3. Verify all prerequisites are installed
4. Check database connectivity
5. Ensure all ports are available

Happy expense splitting! 🎉
