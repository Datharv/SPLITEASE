# SplitEase - Quick Start Guide

Get up and running in 5 minutes! ⚡

## 🚀 Fastest Way to Start

### Using Docker (Recommended)

```bash
# 1. Navigate to project
cd splitease

# 2. Start everything
docker-compose up -d

# 3. Wait 30 seconds for services to start

# 4. Open browser
# Frontend: http://localhost:3000
# Backend: http://localhost:8080
```

**That's it!** Create an account and start splitting expenses.

## 🔧 Manual Setup (5 minutes)

### Prerequisites Check

```bash
# Check Java
java -version  # Need 17+

# Check Maven
mvn -version   # Need 3.6+

# Check Node
node -version  # Need 18+

# Check PostgreSQL
psql --version # Need 12+
```

### Step 1: Database (1 minute)

```bash
# Create database
createdb splitease

# Or using psql
psql -U postgres -c "CREATE DATABASE splitease;"
```

### Step 2: Backend (2 minutes)

```bash
cd backend

# Build and run
mvn spring-boot:run

# Wait for: "Started SplitEaseApplication"
```

Backend running on: http://localhost:8080

### Step 3: Frontend (2 minutes)

```bash
# Open new terminal
cd frontend

# Install and run
npm install
npm run dev
```

Frontend running on: http://localhost:3000

## 🎯 First Steps in the App

### 1. Create Account
- Open http://localhost:3000
- Click "Sign up"
- Fill in details
- Click "Sign Up"

### 2. Create Group
- Click "+ Create Group"
- Name: "My First Group"
- Click "Create"

### 3. Add Expense
- Click on your group
- Click "+ Add Expense"
- Description: "Test Expense"
- Amount: 100
- Split Type: Equal
- Add participants
- Click "Create"

### 4. View Balance
- Click "Balances" tab
- See who owes whom
- View suggested settlements

## 📝 Quick API Test

```bash
# 1. Create user
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"username":"test","email":"test@test.com","password":"test123","fullName":"Test User"}'

# 2. Login
TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usernameOrEmail":"test","password":"test123"}' \
  | jq -r '.token')

# 3. Create group
curl -X POST http://localhost:8080/api/groups \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"Test Group"}'

# 4. Add expense
curl -X POST http://localhost:8080/api/expenses \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "groupId":1,
    "description":"Test",
    "amount":100,
    "paidById":1,
    "splitType":"EQUAL",
    "splits":[{"userId":1}]
  }'

# 5. Check balance
curl http://localhost:8080/api/balances/group/1 \
  -H "Authorization: Bearer $TOKEN"
```

## 🐛 Quick Troubleshooting

### Backend won't start

```bash
# Check if port 8080 is free
lsof -i :8080  # macOS/Linux
netstat -ano | findstr :8080  # Windows

# Check PostgreSQL is running
psql -U postgres -c "SELECT 1"
```

### Frontend won't start

```bash
# Clear cache and reinstall
rm -rf node_modules package-lock.json
npm install
```

### Can't connect to database

```bash
# Check PostgreSQL status
sudo systemctl status postgresql  # Linux
brew services list  # macOS

# Start PostgreSQL
sudo systemctl start postgresql  # Linux
brew services start postgresql  # macOS
```

### Docker issues

```bash
# Stop all containers
docker-compose down

# Remove volumes and restart
docker-compose down -v
docker-compose up -d

# View logs
docker-compose logs -f
```

## 📚 Next Steps

1. **Read the docs**: Check out README.md for full features
2. **Explore API**: See API.md for all endpoints
3. **Understand architecture**: Read ARCHITECTURE.md
4. **Run tests**: `cd backend && mvn test`
5. **Customize**: Modify code to fit your needs

## 🎓 Common Use Cases

### Split dinner bill equally
```json
{
  "description": "Dinner",
  "amount": 150,
  "splitType": "EQUAL",
  "splits": [
    {"userId": 1},
    {"userId": 2},
    {"userId": 3}
  ]
}
```
Result: Each person owes $50

### Split rent by percentage
```json
{
  "description": "Rent",
  "amount": 1500,
  "splitType": "PERCENTAGE",
  "splits": [
    {"userId": 1, "percentage": 50},
    {"userId": 2, "percentage": 30},
    {"userId": 3, "percentage": 20}
  ]
}
```
Result: $750, $450, $300

### Split shopping with exact amounts
```json
{
  "description": "Shopping",
  "amount": 100,
  "splitType": "EXACT",
  "splits": [
    {"userId": 1, "amount": 60},
    {"userId": 2, "amount": 40}
  ]
}
```
Result: Person 1 owes $60, Person 2 owes $40

## 🔑 Key Endpoints

| Endpoint | Method | Purpose |
|----------|--------|---------|
| `/api/auth/signup` | POST | Create account |
| `/api/auth/login` | POST | Login |
| `/api/groups` | POST | Create group |
| `/api/groups/{id}/members` | POST | Add member |
| `/api/expenses` | POST | Add expense |
| `/api/balances/group/{id}` | GET | Get balances |
| `/api/settlements` | POST | Record payment |

## 💡 Pro Tips

1. **Use Docker**: Easiest way to get started
2. **Check logs**: `docker-compose logs -f` for debugging
3. **Test API**: Use curl or Postman before UI
4. **Read errors**: Error messages are descriptive
5. **Check balance**: Always verify calculations
6. **Settle regularly**: Keep balances up to date

## 📞 Need Help?

1. Check SETUP.md for detailed instructions
2. Review troubleshooting section above
3. Check application logs
4. Verify all services are running
5. Ensure database is accessible

## ⚡ Performance Tips

- Use pagination for large lists
- Index database properly (already done)
- Cache balance calculations (future enhancement)
- Use connection pooling (already configured)

## 🎉 You're Ready!

Start splitting expenses with ease! 

**Happy splitting!** 💰✨

---

**Time to get started**: 5 minutes  
**Difficulty**: Easy  
**Prerequisites**: Docker OR (Java + Maven + Node + PostgreSQL)
