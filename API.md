# SplitEase API Documentation

Base URL: `http://localhost:8080/api`

## 📋 Table of Contents
- [Authentication](#authentication)
- [Users](#users)
- [Groups](#groups)
- [Expenses](#expenses)
- [Balances](#balances)
- [Settlements](#settlements)
- [Error Responses](#error-responses)

---

## 🔐 Authentication

All endpoints except `/auth/*` require JWT authentication.

**Header Format:**
```
Authorization: Bearer <jwt_token>
```

### Signup

Create a new user account.

**Endpoint:** `POST /auth/signup`

**Request Body:**
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123",
  "fullName": "John Doe",
  "phoneNumber": "+1234567890"
}
```

**Response:** `201 Created`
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

**Validation Rules:**
- `username`: 3-50 characters, required
- `email`: Valid email format, required
- `password`: Minimum 6 characters, required
- `fullName`: Optional
- `phoneNumber`: Optional

### Login

Authenticate existing user.

**Endpoint:** `POST /auth/login`

**Request Body:**
```json
{
  "usernameOrEmail": "john_doe",
  "password": "password123"
}
```

**Response:** `200 OK`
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

---

## 👥 Groups

### Create Group

**Endpoint:** `POST /groups`

**Headers:** `Authorization: Bearer <token>`

**Request Body:**
```json
{
  "name": "Trip to Paris",
  "description": "Summer vacation expenses"
}
```

**Response:** `201 Created`
```json
{
  "id": 1,
  "name": "Trip to Paris",
  "description": "Summer vacation expenses",
  "createdById": 1,
  "createdByName": "John Doe",
  "active": true,
  "members": [
    {
      "userId": 1,
      "username": "john_doe",
      "fullName": "John Doe",
      "role": "ADMIN",
      "active": true,
      "joinedAt": "2024-01-15T10:30:00"
    }
  ],
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

### Get Group Details

**Endpoint:** `GET /groups/{id}`

**Headers:** `Authorization: Bearer <token>`

**Response:** `200 OK`
```json
{
  "id": 1,
  "name": "Trip to Paris",
  "description": "Summer vacation expenses",
  "createdById": 1,
  "createdByName": "John Doe",
  "active": true,
  "members": [...],
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

### Get My Groups

**Endpoint:** `GET /groups/my-groups?page=0&size=10`

**Headers:** `Authorization: Bearer <token>`

**Query Parameters:**
- `page`: Page number (default: 0)
- `size`: Page size (default: 20)

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": 1,
      "name": "Trip to Paris",
      "description": "Summer vacation expenses",
      "createdById": 1,
      "createdByName": "John Doe",
      "active": true,
      "members": [...],
      "createdAt": "2024-01-15T10:30:00",
      "updatedAt": "2024-01-15T10:30:00"
    }
  ],
  "pageable": {...},
  "totalElements": 1,
  "totalPages": 1,
  "size": 10,
  "number": 0
}
```

### Add Member to Group

**Endpoint:** `POST /groups/{id}/members`

**Headers:** `Authorization: Bearer <token>`

**Request Body:**
```json
{
  "userId": 2,
  "role": "MEMBER"
}
```

**Roles:** `ADMIN` | `MEMBER`

**Response:** `200 OK` (Updated group object)

**Authorization:** Only group admins can add members

### Remove Member from Group

**Endpoint:** `DELETE /groups/{groupId}/members/{userId}`

**Headers:** `Authorization: Bearer <token>`

**Response:** `204 No Content`

**Authorization:** Only group admins can remove members

### Delete Group

**Endpoint:** `DELETE /groups/{id}`

**Headers:** `Authorization: Bearer <token>`

**Response:** `204 No Content`

**Authorization:** Only group admins can delete groups

---

## 💰 Expenses

### Create Expense

**Endpoint:** `POST /expenses`

**Headers:** `Authorization: Bearer <token>`

#### Equal Split Example
```json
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
  "notes": "Great Italian food!",
  "expenseDate": "2024-01-15T19:30:00",
  "currency": "USD",
  "category": "Food"
}
```

#### Exact Split Example
```json
{
  "groupId": 1,
  "description": "Shopping",
  "amount": 100.00,
  "paidById": 1,
  "splitType": "EXACT",
  "splits": [
    {"userId": 1, "amount": 60.00},
    {"userId": 2, "amount": 40.00}
  ],
  "category": "Shopping"
}
```

#### Percentage Split Example
```json
{
  "groupId": 1,
  "description": "Rent",
  "amount": 1500.00,
  "paidById": 1,
  "splitType": "PERCENTAGE",
  "splits": [
    {"userId": 1, "percentage": 50},
    {"userId": 2, "percentage": 30},
    {"userId": 3, "percentage": 20}
  ],
  "category": "Rent"
}
```

**Response:** `201 Created`
```json
{
  "id": 1,
  "groupId": 1,
  "groupName": "Trip to Paris",
  "description": "Dinner at restaurant",
  "amount": 150.00,
  "paidById": 1,
  "paidByName": "John Doe",
  "splitType": "EQUAL",
  "notes": "Great Italian food!",
  "expenseDate": "2024-01-15T19:30:00",
  "currency": "USD",
  "category": "Food",
  "splits": [
    {
      "userId": 1,
      "userName": "John Doe",
      "amount": 50.00,
      "percentage": null,
      "settled": false
    },
    {
      "userId": 2,
      "userName": "Jane Smith",
      "amount": 50.00,
      "percentage": null,
      "settled": false
    },
    {
      "userId": 3,
      "userName": "Bob Johnson",
      "amount": 50.00,
      "percentage": null,
      "settled": false
    }
  ],
  "createdAt": "2024-01-15T19:35:00",
  "updatedAt": "2024-01-15T19:35:00"
}
```

**Split Type Rules:**
- `EQUAL`: Splits amount equally among all participants
- `EXACT`: Requires exact amounts that sum to total
- `PERCENTAGE`: Requires percentages that sum to 100%

**Validation:**
- Amount must be positive
- At least one participant required
- No duplicate participants
- For EXACT: amounts must sum to total (±0.01 tolerance)
- For PERCENTAGE: percentages must sum to 100%

### Get Expense Details

**Endpoint:** `GET /expenses/{id}`

**Headers:** `Authorization: Bearer <token>`

**Response:** `200 OK` (Expense object)

### Get Group Expenses

**Endpoint:** `GET /expenses/group/{groupId}?page=0&size=20`

**Headers:** `Authorization: Bearer <token>`

**Query Parameters:**
- `page`: Page number (default: 0)
- `size`: Page size (default: 20)

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": 1,
      "groupId": 1,
      "description": "Dinner",
      "amount": 150.00,
      "paidById": 1,
      "paidByName": "John Doe",
      "splitType": "EQUAL",
      "splits": [...],
      "createdAt": "2024-01-15T19:35:00"
    }
  ],
  "pageable": {...},
  "totalElements": 1,
  "totalPages": 1
}
```

### Delete Expense

**Endpoint:** `DELETE /expenses/{id}`

**Headers:** `Authorization: Bearer <token>`

**Response:** `204 No Content`

---

## 📊 Balances

### Get Group Balance

Calculate balances and optimized settlements for a group.

**Endpoint:** `GET /balances/group/{groupId}`

**Headers:** `Authorization: Bearer <token>`

**Response:** `200 OK`
```json
{
  "groupId": 1,
  "groupName": "Trip to Paris",
  "userBalances": [
    {
      "userId": 1,
      "userName": "John Doe",
      "totalPaid": 300.00,
      "totalOwed": 150.00,
      "netBalance": 150.00
    },
    {
      "userId": 2,
      "userName": "Jane Smith",
      "totalPaid": 100.00,
      "totalOwed": 150.00,
      "netBalance": -50.00
    },
    {
      "userId": 3,
      "userName": "Bob Johnson",
      "totalPaid": 0.00,
      "totalOwed": 100.00,
      "netBalance": -100.00
    }
  ],
  "simplifiedDebts": [
    {
      "fromUserId": 3,
      "fromUserName": "Bob Johnson",
      "toUserId": 1,
      "toUserName": "John Doe",
      "amount": 100.00
    },
    {
      "fromUserId": 2,
      "fromUserName": "Jane Smith",
      "toUserId": 1,
      "toUserName": "John Doe",
      "amount": 50.00
    }
  ]
}
```

**Balance Interpretation:**
- `totalPaid`: Total amount user has paid for expenses
- `totalOwed`: Total amount user owes from expense splits
- `netBalance`: 
  - Positive = Others owe this user
  - Negative = This user owes others
  - Zero = All settled up

**Simplified Debts:**
- Optimized list of payments to settle all debts
- Minimizes number of transactions
- Uses greedy algorithm for optimization

---

## 💸 Settlements

### Create Settlement

Record a payment between users.

**Endpoint:** `POST /settlements`

**Headers:** `Authorization: Bearer <token>`

**Request Body:**
```json
{
  "groupId": 1,
  "payerId": 2,
  "payeeId": 1,
  "amount": 50.00,
  "notes": "Paid via bank transfer",
  "settlementDate": "2024-01-16T10:00:00",
  "currency": "USD"
}
```

**Response:** `201 Created`
```json
{
  "id": 1,
  "groupId": 1,
  "groupName": "Trip to Paris",
  "payerId": 2,
  "payerName": "Jane Smith",
  "payeeId": 1,
  "payeeName": "John Doe",
  "amount": 50.00,
  "notes": "Paid via bank transfer",
  "settlementDate": "2024-01-16T10:00:00",
  "currency": "USD",
  "createdAt": "2024-01-16T10:05:00"
}
```

**Validation:**
- Payer and payee must be different users
- Amount must be positive
- Both users must be members of the group

### Get Settlement Details

**Endpoint:** `GET /settlements/{id}`

**Headers:** `Authorization: Bearer <token>`

**Response:** `200 OK` (Settlement object)

### Get Group Settlements

**Endpoint:** `GET /settlements/group/{groupId}?page=0&size=20`

**Headers:** `Authorization: Bearer <token>`

**Query Parameters:**
- `page`: Page number (default: 0)
- `size`: Page size (default: 20)

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": 1,
      "groupId": 1,
      "payerId": 2,
      "payerName": "Jane Smith",
      "payeeId": 1,
      "payeeName": "John Doe",
      "amount": 50.00,
      "settlementDate": "2024-01-16T10:00:00",
      "createdAt": "2024-01-16T10:05:00"
    }
  ],
  "pageable": {...},
  "totalElements": 1,
  "totalPages": 1
}
```

---

## ❌ Error Responses

### Standard Error Format

```json
{
  "status": 400,
  "message": "Error description",
  "timestamp": "2024-01-15T10:30:00"
}
```

### Validation Error Format

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2024-01-15T10:30:00",
  "errors": {
    "username": "Username is required",
    "email": "Email must be valid"
  }
}
```

### HTTP Status Codes

| Code | Description |
|------|-------------|
| 200 | OK - Request successful |
| 201 | Created - Resource created successfully |
| 204 | No Content - Request successful, no content to return |
| 400 | Bad Request - Invalid input or validation error |
| 401 | Unauthorized - Missing or invalid authentication |
| 403 | Forbidden - Insufficient permissions |
| 404 | Not Found - Resource not found |
| 500 | Internal Server Error - Server error |

### Common Error Scenarios

#### 401 Unauthorized
```json
{
  "status": 401,
  "message": "Invalid or expired token",
  "timestamp": "2024-01-15T10:30:00"
}
```

**Causes:**
- Missing Authorization header
- Invalid JWT token
- Expired token (24 hours default)

**Solution:** Login again to get a new token

#### 400 Bad Request - Validation
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2024-01-15T10:30:00",
  "errors": {
    "amount": "Amount must be greater than 0",
    "splits": "At least one participant is required"
  }
}
```

#### 400 Bad Request - Business Logic
```json
{
  "status": 400,
  "message": "Split amounts (90.00) must sum to expense amount (100.00)",
  "timestamp": "2024-01-15T10:30:00"
}
```

#### 404 Not Found
```json
{
  "status": 404,
  "message": "Group not found with id: 999",
  "timestamp": "2024-01-15T10:30:00"
}
```

#### 403 Forbidden
```json
{
  "status": 403,
  "message": "Only group admins can perform this action",
  "timestamp": "2024-01-15T10:30:00"
}
```

---

## 📝 Notes

### Pagination

All list endpoints support pagination with these parameters:
- `page`: Zero-based page number (default: 0)
- `size`: Number of items per page (default: 20, max: 100)

### Date Format

All dates use ISO 8601 format: `YYYY-MM-DDTHH:mm:ss`

Example: `2024-01-15T19:30:00`

### Currency

Currently supports currency codes (e.g., "USD", "EUR", "GBP").
All amounts within a group should use the same currency.

### Decimal Precision

All monetary amounts use 2 decimal places.
The system handles rounding to ensure splits sum exactly to expense amount.

### Rate Limiting

Consider implementing rate limiting in production:
- Authentication endpoints: 5 requests per minute
- Other endpoints: 100 requests per minute

---

## 🔧 Testing with cURL

### Complete Flow Example

```bash
# 1. Signup
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","email":"alice@test.com","password":"pass123","fullName":"Alice"}'

# 2. Login and save token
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
  -H "Authorization: Bearer $TOKEN" | jq
```

---

**API Version:** 1.0.0  
**Last Updated:** 2024-01-15
