# SplitEase - Expense Splitting Application

A production-ready expense sharing system similar to Splitwise, built with Spring Boot and React.

## 🎯 Features

### Core Functionality
- **User Authentication**: JWT-based secure authentication with signup/login
- **Group Management**: Create groups, add/remove members, assign roles (admin/member)
- **Expense Management**: Add expenses with multiple split types
  - **Equal Split**: Divide equally among participants
  - **Exact Split**: Specify exact amounts for each person
  - **Percentage Split**: Split based on percentages
- **Balance Calculation**: Real-time balance tracking with optimized debt simplification
- **Settlement System**: Record payments and update balances automatically

### Technical Highlights
- **Debt Simplification Algorithm**: Minimizes number of transactions using greedy approach
- **Financial Accuracy**: Careful rounding handling to ensure splits sum exactly to expense amount
- **Clean Architecture**: Layered design (Controller → Service → Repository)
- **Comprehensive Validation**: Input validation with proper error messages
- **Exception Handling**: Global exception handler for consistent API responses

## 🏗️ Architecture

### Backend Stack
- **Java 17** + **Spring Boot 3.2**
- **Spring Data JPA** with Hibernate
- **Spring Security** with JWT authentication
- **PostgreSQL** database
- **Maven** for dependency management

### Project Structure
```
backend/
├── src/main/java/com/splitease/
│   ├── controller/          # REST API endpoints
│   ├── service/             # Business logic
│   ├── repository/          # Data access layer
│   ├── entity/              # JPA entities
│   ├── dto/                 # Data transfer objects
│   ├── security/            # JWT & security config
│   ├── exception/           # Exception handling
│   └── enums/               # Enumerations
└── src/test/java/           # Unit tests
```

## 📊 Database Schema

### Entities
1. **User**: Registered users with authentication
2. **Group**: Collection of users sharing expenses
3. **GroupMember**: Many-to-many relationship with roles
4. **Expense**: Financial transactions within groups
5. **ExpenseSplit**: How expenses are divided
6. **Settlement**: Payment records between users

### Key Relationships
- User ↔ Group (many-to-many via GroupMember)
- Group → Expense (one-to-many)
- Expense → ExpenseSplit (one-to-many)
- Group → Settlement (one-to-many)

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+
- Docker & Docker Compose (optional)

### Local Setup

#### 1. Database Setup
```bash
# Create PostgreSQL database
createdb splitease

# Or using psql
psql -U postgres
CREATE DATABASE splitease;
```

#### 2. Configure Application
Edit `backend/src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/splitease
    username: your_username
    password: your_password

jwt:
  secret: your-256-bit-secret-key-change-this
  expiration: 86400000
```

#### 3. Build and Run
```bash
cd backend

# Build
mvn clean install

# Run
mvn spring-boot:run

# Or run jar directly
java -jar target/splitease-backend-1.0.0.jar
```

The API will be available at `http://localhost:8080`

### Docker Setup

```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

## 📡 API Documentation

### Authentication Endpoints

#### Signup
```http
POST /api/auth/signup
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123",
  "fullName": "John Doe",
  "phoneNumber": "+1234567890"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "usernameOrEmail": "john_doe",
  "password": "password123"
}
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "userId": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "fullName": "John Doe"
}
```

### Group Endpoints

#### Create Group
```http
POST /api/groups
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "Trip to Paris",
  "description": "Summer vacation expenses"
}
```

#### Get My Groups
```http
GET /api/groups/my-groups?page=0&size=10
Authorization: Bearer {token}
```

#### Add Member
```http
POST /api/groups/{groupId}/members
Authorization: Bearer {token}
Content-Type: application/json

{
  "userId": 2,
  "role": "MEMBER"
}
```

### Expense Endpoints

#### Create Expense (Equal Split)
```http
POST /api/expenses
Authorization: Bearer {token}
Content-Type: application/json

{
  "groupId": 1,
  "description": "Dinner at restaurant",
  "amount": 150.00,
  "paidById": 1,
  "splitType": "EQUAL",
  "splits": [
    {"userId": 1},
    {"userId": 2},
    {"userId": 3}
  ],
  "notes": "Great food!",
  "category": "Food"
}
```

#### Create Expense (Exact Split)
```http
POST /api/expenses
Authorization: Bearer {token}
Content-Type: application/json

{
  "groupId": 1,
  "description": "Shopping",
  "amount": 100.00,
  "paidById": 1,
  "splitType": "EXACT",
  "splits": [
    {"userId": 1, "amount": 60.00},
    {"userId": 2, "amount": 40.00}
  ]
}
```

#### Create Expense (Percentage Split)
```http
POST /api/expenses
Authorization: Bearer {token}
Content-Type: application/json

{
  "groupId": 1,
  "description": "Rent",
  "amount": 1000.00,
  "paidById": 1,
  "splitType": "PERCENTAGE",
  "splits": [
    {"userId": 1, "percentage": 60},
    {"userId": 2, "percentage": 40}
  ]
}
```

#### Get Group Expenses
```http
GET /api/expenses/group/{groupId}?page=0&size=20
Authorization: Bearer {token}
```

### Balance Endpoints

#### Get Group Balance
```http
GET /api/balances/group/{groupId}
Authorization: Bearer {token}
```

Response:
```json
{
  "groupId": 1,
  "groupName": "Trip to Paris",
  "userBalances": [
    {
      "userId": 1,
      "userName": "Alice",
      "totalPaid": 300.00,
      "totalOwed": 150.00,
      "netBalance": 150.00
    },
    {
      "userId": 2,
      "userName": "Bob",
      "totalPaid": 100.00,
      "totalOwed": 150.00,
      "netBalance": -50.00
    }
  ],
  "simplifiedDebts": [
    {
      "fromUserId": 2,
      "fromUserName": "Bob",
      "toUserId": 1,
      "toUserName": "Alice",
      "amount": 50.00
    }
  ]
}
```

### Settlement Endpoints

#### Create Settlement
```http
POST /api/settlements
Authorization: Bearer {token}
Content-Type: application/json

{
  "groupId": 1,
  "payerId": 2,
  "payeeId": 1,
  "amount": 50.00,
  "notes": "Paid via bank transfer"
}
```

#### Get Group Settlements
```http
GET /api/settlements/group/{groupId}?page=0&size=20
Authorization: Bearer {token}
```

## 🧮 Debt Simplification Algorithm

The balance calculation engine uses a **greedy algorithm** to minimize transactions:

### Example Scenario
```
Initial debts:
- Alice owes Bob $100
- Bob owes Charlie $100

Without optimization: 2 transactions
With optimization: 1 transaction (Alice pays Charlie $100 directly)
```

### Algorithm Steps
1. Calculate net balance for each user (paid - owed)
2. Separate into creditors (positive) and debtors (negative)
3. Sort both by absolute amount (descending)
4. Match largest debtor with largest creditor
5. Settle minimum of their balances
6. Repeat until all debts settled

**Time Complexity**: O(n log n) due to sorting  
**Space Complexity**: O(n)

## 🧪 Testing

### Run Unit Tests
```bash
mvn test
```

### Test Coverage
- **ExpenseServiceTest**: Split calculation logic (equal, exact, percentage)
- **BalanceServiceTest**: Debt simplification algorithm
- Edge cases: unequal splits, partial settlements, rounding

### Manual Testing with Sample Data

```bash
# 1. Create users
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","email":"alice@test.com","password":"pass123","fullName":"Alice"}'

curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"username":"bob","email":"bob@test.com","password":"pass123","fullName":"Bob"}'

# 2. Login as Alice
TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usernameOrEmail":"alice","password":"pass123"}' \
  | jq -r '.token')

# 3. Create group
curl -X POST http://localhost:8080/api/groups \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"Roommates","description":"Apartment expenses"}'

# 4. Add expense
curl -X POST http://localhost:8080/api/expenses \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "groupId":1,
    "description":"Groceries",
    "amount":100,
    "paidById":1,
    "splitType":"EQUAL",
    "splits":[{"userId":1},{"userId":2}]
  }'

# 5. Check balances
curl http://localhost:8080/api/balances/group/1 \
  -H "Authorization: Bearer $TOKEN"
```

## 🔒 Security

- **Password Hashing**: BCrypt with salt
- **JWT Tokens**: 256-bit secret key, 24-hour expiration
- **CORS**: Configured for frontend origins
- **Input Validation**: Jakarta Validation annotations
- **SQL Injection**: Protected via JPA/Hibernate
- **Authentication**: Required for all endpoints except /auth/*

### Production Security Checklist
- [ ] Change JWT secret to strong random value
- [ ] Use HTTPS in production
- [ ] Enable rate limiting
- [ ] Set up database connection pooling
- [ ] Configure proper CORS origins
- [ ] Enable audit logging
- [ ] Set up monitoring and alerts

## 📈 Performance Considerations

- **Database Indexing**: Applied on foreign keys and frequently queried columns
- **Lazy Loading**: Used for entity relationships to avoid N+1 queries
- **Pagination**: Implemented for list endpoints
- **Connection Pooling**: HikariCP (Spring Boot default)
- **Caching**: Can be added with Spring Cache for balance calculations

## 🐛 Troubleshooting

### Common Issues

**Database Connection Error**
```
Solution: Verify PostgreSQL is running and credentials are correct
```

**JWT Token Invalid**
```
Solution: Check token expiration, ensure secret key matches
```

**Split Amounts Don't Sum to Total**
```
Solution: Use exact amounts with 2 decimal places, algorithm handles rounding
```

## 📝 License

This project is licensed under the MIT License.

## 👥 Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open Pull Request

## 📧 Contact

For questions or support, please open an issue on GitHub.

---

**Built with ❤️ using Spring Boot and modern Java practices**
