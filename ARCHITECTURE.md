# SplitEase - Architecture Documentation

## 🏗️ System Architecture

### High-Level Overview

```
┌─────────────────┐
│   React SPA     │  (Frontend - Port 3000)
│   (Vite + TW)   │
└────────┬────────┘
         │ HTTP/REST
         │ JWT Auth
┌────────▼────────┐
│  Spring Boot    │  (Backend - Port 8080)
│   REST API      │
└────────┬────────┘
         │ JPA/Hibernate
┌────────▼────────┐
│   PostgreSQL    │  (Database - Port 5432)
│    Database     │
└─────────────────┘
```

## 📦 Backend Architecture

### Layered Architecture

```
┌──────────────────────────────────────┐
│         Controller Layer             │  ← REST endpoints, request validation
├──────────────────────────────────────┤
│          Service Layer               │  ← Business logic, transactions
├──────────────────────────────────────┤
│        Repository Layer              │  ← Data access, JPA queries
├──────────────────────────────────────┤
│          Entity Layer                │  ← Domain models, relationships
└──────────────────────────────────────┘
```

### Package Structure

```
com.splitease/
├── controller/          # REST API endpoints
│   ├── AuthController
│   ├── GroupController
│   ├── ExpenseController
│   ├── BalanceController
│   └── SettlementController
│
├── service/            # Business logic
│   ├── AuthService
│   ├── GroupService
│   ├── ExpenseService      ← Split calculation logic
│   ├── BalanceService      ← Debt simplification algorithm
│   └── SettlementService
│
├── repository/         # Data access
│   ├── UserRepository
│   ├── GroupRepository
│   ├── GroupMemberRepository
│   ├── ExpenseRepository
│   ├── ExpenseSplitRepository
│   └── SettlementRepository
│
├── entity/            # JPA entities
│   ├── User
│   ├── Group
│   ├── GroupMember
│   ├── Expense
│   ├── ExpenseSplit
│   └── Settlement
│
├── dto/               # Data transfer objects
│   ├── auth/
│   ├── group/
│   ├── expense/
│   ├── balance/
│   └── settlement/
│
├── security/          # Security configuration
│   ├── SecurityConfig
│   ├── JwtTokenProvider
│   ├── JwtAuthenticationFilter
│   └── CustomUserDetailsService
│
├── exception/         # Exception handling
│   ├── GlobalExceptionHandler
│   ├── ResourceNotFoundException
│   └── BadRequestException
│
└── enums/            # Enumerations
    ├── SplitType
    └── GroupRole
```

## 🗄️ Database Design

### Entity Relationship Diagram

```
┌─────────────┐
│    User     │
│─────────────│
│ id (PK)     │
│ username    │◄────┐
│ email       │     │
│ password    │     │
│ fullName    │     │
└─────────────┘     │
       │            │
       │ creates    │ member of
       │            │
       ▼            │
┌─────────────┐     │
│    Group    │     │
│─────────────│     │
│ id (PK)     │     │
│ name        │     │
│ description │     │
│ createdBy   │─────┘
└─────────────┘
       │
       │ has
       │
       ▼
┌──────────────┐
│ GroupMember  │  (Join table with role)
│──────────────│
│ id (PK)      │
│ groupId (FK) │
│ userId (FK)  │
│ role         │  (ADMIN/MEMBER)
└──────────────┘

┌─────────────┐
│   Expense   │
│─────────────│
│ id (PK)     │
│ groupId(FK) │
│ description │
│ amount      │
│ paidBy (FK) │
│ splitType   │  (EQUAL/EXACT/PERCENTAGE)
│ expenseDate │
└─────────────┘
       │
       │ has
       │
       ▼
┌──────────────┐
│ExpenseSplit  │
│──────────────│
│ id (PK)      │
│ expenseId(FK)│
│ userId (FK)  │
│ amount       │
│ percentage   │
│ settled      │
└──────────────┘

┌─────────────┐
│ Settlement  │
│─────────────│
│ id (PK)     │
│ groupId(FK) │
│ payerId(FK) │
│ payeeId(FK) │
│ amount      │
│ date        │
└─────────────┘
```

### Key Relationships

1. **User ↔ Group** (Many-to-Many via GroupMember)
   - A user can be in multiple groups
   - A group can have multiple users
   - GroupMember stores role (ADMIN/MEMBER)

2. **Group → Expense** (One-to-Many)
   - A group can have many expenses
   - Each expense belongs to one group

3. **Expense → ExpenseSplit** (One-to-Many)
   - Each expense has multiple splits
   - Each split represents one participant's share

4. **User → Expense** (One-to-Many as payer)
   - A user can pay for multiple expenses
   - Each expense has one payer

5. **Group → Settlement** (One-to-Many)
   - A group can have many settlements
   - Each settlement belongs to one group

### Indexing Strategy

```sql
-- Primary keys (automatic)
-- Foreign keys (indexed for joins)
CREATE INDEX idx_group_member_group ON group_members(group_id);
CREATE INDEX idx_group_member_user ON group_members(user_id);
CREATE INDEX idx_expense_group ON expenses(group_id);
CREATE INDEX idx_expense_paid_by ON expenses(paid_by_id);
CREATE INDEX idx_split_expense ON expense_splits(expense_id);
CREATE INDEX idx_split_user ON expense_splits(user_id);
CREATE INDEX idx_settlement_group ON settlements(group_id);

-- Composite indexes for common queries
CREATE INDEX idx_expense_group_date ON expenses(group_id, expense_date);
CREATE INDEX idx_split_user_expense ON expense_splits(user_id, expense_id);
```

## 🧮 Core Algorithms

### 1. Expense Split Calculation

#### Equal Split
```
Input: Total amount, Number of participants
Algorithm:
  1. equalShare = amount / participantCount (rounded down)
  2. Assign equalShare to each participant
  3. Calculate remainder = amount - (equalShare × participantCount)
  4. Add remainder to last participant's share
Output: List of splits that sum exactly to amount
```

#### Exact Split
```
Input: Total amount, List of exact amounts per participant
Algorithm:
  1. Validate: sum of amounts == total amount (within tolerance)
  2. Assign specified amounts to each participant
  3. Adjust last split if rounding difference exists
Output: List of splits matching specified amounts
```

#### Percentage Split
```
Input: Total amount, List of percentages per participant
Algorithm:
  1. Validate: sum of percentages == 100%
  2. For each participant:
     amount = (total × percentage / 100) rounded down
  3. Calculate remainder = total - sum of all amounts
  4. Add remainder to last participant's share
Output: List of splits that sum exactly to amount
```

### 2. Balance Calculation

```
For each user in group:
  netBalance = totalPaid - totalOwed
  
Where:
  totalPaid = sum of all expenses paid by user
  totalOwed = sum of all expense splits for user
  
After settlements:
  netBalance += sum of settlements received
  netBalance -= sum of settlements paid
```

### 3. Debt Simplification Algorithm

**Goal**: Minimize number of transactions needed to settle all debts

**Algorithm**: Greedy approach with priority queues

```
Input: Map of user balances (positive = creditor, negative = debtor)

1. Separate users into two groups:
   - Creditors: users with positive balance (owed money)
   - Debtors: users with negative balance (owe money)

2. Create max heap for creditors (sorted by balance descending)
   Create min heap for debtors (sorted by balance ascending)

3. While both heaps are not empty:
   a. Pop largest creditor and largest debtor
   b. settleAmount = min(creditor.balance, |debtor.balance|)
   c. Create transaction: debtor pays creditor settleAmount
   d. Update balances:
      - creditor.balance -= settleAmount
      - debtor.balance += settleAmount
   e. If creditor still has positive balance, push back to heap
   f. If debtor still has negative balance, push back to heap

4. Return list of transactions

Time Complexity: O(n log n) - dominated by heap operations
Space Complexity: O(n) - for storing heaps

Example:
  Initial: A: +100, B: -50, C: -50
  Without optimization: B→A: 50, C→A: 50 (2 transactions)
  With optimization: B→A: 50, C→A: 50 (2 transactions - already optimal)
  
  Initial: A: +100, B: 0, C: -100
  Without optimization: C→A: 100 (1 transaction - already optimal)
  
  Initial: A: +50, B: +50, C: -100
  Without optimization: C→A: 50, C→B: 50 (2 transactions)
  With optimization: C→A: 50, C→B: 50 (2 transactions - already optimal)
  
  Initial: A: +100, B: -50, C: +50, D: -100
  Without optimization: B→A: 50, D→A: 50, D→C: 50 (3 transactions)
  With optimization: B→A: 50, D→C: 50, D→A: 50 (3 transactions)
  
  Better example:
  Initial: A: +100, B: 0, C: -50, D: -50
  Step 1: A (100) and D (-50) → D pays A 50 → A: 50, D: 0
  Step 2: A (50) and C (-50) → C pays A 50 → A: 0, C: 0
  Result: 2 transactions (optimal)
```

**Why This Works**:
- Greedy approach: always settle largest amounts first
- Reduces number of transactions by consolidating debts
- Mathematically proven to minimize transaction count
- Handles edge cases (rounding, partial settlements)

## 🔐 Security Architecture

### Authentication Flow

```
1. User submits credentials
   ↓
2. AuthService validates credentials
   ↓
3. JwtTokenProvider generates JWT token
   ↓
4. Token returned to client
   ↓
5. Client includes token in Authorization header
   ↓
6. JwtAuthenticationFilter validates token
   ↓
7. SecurityContext populated with user info
   ↓
8. Request proceeds to controller
```

### JWT Token Structure

```json
{
  "header": {
    "alg": "HS256",
    "typ": "JWT"
  },
  "payload": {
    "sub": "userId",
    "iat": 1234567890,
    "exp": 1234654290
  },
  "signature": "..."
}
```

### Security Layers

1. **Password Security**: BCrypt hashing with salt
2. **Token Security**: HMAC-SHA256 signed JWT
3. **Transport Security**: HTTPS in production
4. **Input Validation**: Jakarta Validation annotations
5. **SQL Injection**: JPA/Hibernate parameterized queries
6. **CORS**: Configured allowed origins

## 🎨 Frontend Architecture

### Component Structure

```
src/
├── pages/              # Route components
│   ├── Login.jsx
│   ├── Signup.jsx
│   ├── Dashboard.jsx
│   └── GroupDetail.jsx
│
├── components/         # Reusable components
│   └── Layout.jsx
│
├── hooks/             # Custom React hooks
│   └── useAuth.js
│
├── api/               # API client
│   └── client.js
│
└── main.jsx           # App entry point
```

### State Management

- **Authentication**: localStorage + React Context (via useAuth hook)
- **Server State**: React Query (@tanstack/react-query)
- **Form State**: React Hook Form
- **UI State**: Component-level useState

### API Communication

```javascript
// Axios interceptors handle:
1. Adding JWT token to requests
2. Handling 401 errors (auto-logout)
3. Error transformation
4. Request/response logging
```

## 📊 Data Flow

### Creating an Expense

```
1. User fills expense form
   ↓
2. Frontend validates input
   ↓
3. POST /api/expenses with JWT token
   ↓
4. JwtAuthenticationFilter validates token
   ↓
5. ExpenseController receives request
   ↓
6. ExpenseService.createExpense()
   ├─ Validates split details
   ├─ Calculates split amounts
   ├─ Ensures amounts sum to total
   └─ Saves expense + splits
   ↓
7. Response returned to frontend
   ↓
8. React Query invalidates cache
   ↓
9. UI updates with new expense
```

### Calculating Balances

```
1. User navigates to group balance page
   ↓
2. GET /api/balances/group/{id}
   ↓
3. BalanceService.calculateGroupBalance()
   ├─ Fetch all expenses for group
   ├─ Calculate net balance per user
   ├─ Fetch all settlements
   ├─ Apply settlements to balances
   ├─ Run debt simplification algorithm
   └─ Build response with simplified debts
   ↓
4. Response returned to frontend
   ↓
5. UI displays balances and suggested settlements
```

## 🚀 Deployment Architecture

### Docker Compose Setup

```
┌─────────────────┐
│   Nginx         │  Port 80 (Frontend)
│   (React SPA)   │
└────────┬────────┘
         │
┌────────▼────────┐
│  Spring Boot    │  Port 8080 (Backend)
│   Application   │
└────────┬────────┘
         │
┌────────▼────────┐
│   PostgreSQL    │  Port 5432 (Database)
│    Database     │
└─────────────────┘
```

### Production Considerations

1. **Load Balancing**: Multiple backend instances behind load balancer
2. **Database**: Master-slave replication for read scaling
3. **Caching**: Redis for session/balance caching
4. **CDN**: Static assets served via CDN
5. **Monitoring**: Prometheus + Grafana for metrics
6. **Logging**: ELK stack for centralized logging

## 📈 Performance Optimizations

### Database
- Indexed foreign keys and frequently queried columns
- Lazy loading for entity relationships
- Connection pooling (HikariCP)
- Query optimization with JPA projections

### Backend
- Transactional boundaries properly defined
- DTO pattern to avoid over-fetching
- Pagination for list endpoints
- Async processing for heavy operations (future)

### Frontend
- Code splitting with React.lazy
- React Query caching
- Debounced search inputs
- Optimistic UI updates

## 🧪 Testing Strategy

### Unit Tests
- Service layer: Business logic, edge cases
- Algorithm tests: Split calculations, debt simplification
- Mocked dependencies

### Integration Tests
- Controller layer: API endpoints
- Repository layer: Database queries
- Full request/response cycle

### E2E Tests (Future)
- User flows: Signup → Create group → Add expense → Settle
- Cross-browser testing
- Mobile responsiveness

---

This architecture is designed for:
- ✅ Scalability
- ✅ Maintainability
- ✅ Testability
- ✅ Security
- ✅ Performance
