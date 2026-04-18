# SplitEase - Feature Guide

## 🎯 Complete Feature List

### ✅ Authentication
- Sign up with username, email, password
- Login with username or email
- JWT token-based authentication
- Automatic logout on token expiry
- Profile dropdown showing User ID

### ✅ Groups
- Create groups with name and description
- View all your groups on dashboard
- Add members to groups (by User ID)
- View group members with roles
- Delete groups (admin only)

### ✅ Expenses
- Add expenses with description and amount
- Three split types:
  - **Equal**: Split equally among participants
  - **Exact**: Specify exact amounts
  - **Percentage**: Split by percentages
- Select participants from group members
- Add category and notes
- View all group expenses
- Delete expenses

### ✅ Balances
- View who owes whom
- See net balance per user
- Get optimized settlement suggestions
- Debt simplification algorithm minimizes transactions

### ✅ Settlements
- Record payments between users
- Partial payment support
- Automatic balance updates
- Settlement history

---

## 📖 How to Use

### 1. Create Account
1. Go to http://localhost:3000/signup
2. Fill in:
   - Username (unique)
   - Email (unique)
   - Password (min 6 characters)
   - Full Name (optional)
3. Click "Sign Up"
4. Automatically logged in and redirected to dashboard

### 2. Find Your User ID
1. Click on your name in the top right
2. Your User ID is displayed
3. Share this ID with friends to add you to groups

### 3. Create a Group
1. From dashboard, click "+ Create Group"
2. Enter:
   - Group name (e.g., "Roommates", "Trip to Paris")
   - Description (optional)
3. Click "Create"
4. You're automatically added as ADMIN

### 4. Add Members to Group
1. Open the group
2. Click "+ Add Member" button
3. Enter the User ID of the person you want to add
4. Click "Add Member"
5. They'll appear in the Members tab

**Note:** The person must have an account. Ask them for their User ID from their profile.

### 5. Add an Expense

#### Equal Split Example:
1. Open the group
2. Click "+ Add Expense"
3. Fill in:
   - Description: "Dinner at restaurant"
   - Amount: 150
   - Split Type: Equal
   - Select participants (check boxes)
   - Category: "Food" (optional)
   - Notes: "Great Italian place" (optional)
4. Click "Create Expense"

**Result:** $150 split equally among selected participants

#### Exact Split Example:
1. Click "+ Add Expense"
2. Fill in:
   - Description: "Shopping"
   - Amount: 100
   - Split Type: Exact
3. For each participant, enter exact amount
4. Make sure amounts sum to total

**Result:** Each person owes their specified amount

#### Percentage Split Example:
1. Click "+ Add Expense"
2. Fill in:
   - Description: "Rent"
   - Amount: 1500
   - Split Type: Percentage
3. For each participant, enter percentage
4. Make sure percentages sum to 100%

**Result:** Each person owes their percentage of total

### 6. View Balances
1. Open the group
2. Click "Balances" tab
3. See:
   - **User Balances**: Who paid what and who owes what
   - **Net Balance**: 
     - Green (+) = Others owe them
     - Red (-) = They owe others
     - Gray (0) = All settled
   - **Suggested Settlements**: Optimized payment plan

### 7. Record a Settlement
1. In Balances tab, click "Record Settlement"
2. Fill in:
   - Who paid? (select from dropdown)
   - Who received? (select from dropdown)
   - Amount
   - Notes (optional, e.g., "Paid via bank transfer")
3. Click "Record Settlement"
4. Balances automatically update

---

## 💡 Tips & Best Practices

### For Group Admins:
- Add all members before creating expenses
- Use descriptive expense names
- Add categories for better organization
- Record settlements promptly

### For All Users:
- Check balances regularly
- Use suggested settlements for optimal payments
- Add notes to expenses for clarity
- Keep your profile info updated

### Split Type Guide:

**Use EQUAL when:**
- Everyone shares equally (dinner, groceries)
- Simple, fair split

**Use EXACT when:**
- Different people ordered different amounts
- Unequal contributions
- You know exact amounts

**Use PERCENTAGE when:**
- Rent based on room size
- Shared bills with different usage
- Proportional splits

---

## 🎨 UI Features

### Dashboard
- Grid view of all your groups
- Shows member count
- Shows who created the group
- Click any group to open

### Group Detail Page
- **Expenses Tab**: List of all expenses
- **Balances Tab**: Current balances and settlements
- **Members Tab**: List of group members
- Quick actions: Add Expense, Add Member

### Profile Dropdown
- Shows your User ID (for sharing)
- Shows username and email
- Quick access to your info

---

## 🔢 Understanding Balances

### Net Balance Explained:

**Positive Balance (+$50):**
- Others owe you $50
- You paid more than your share
- You should receive money

**Negative Balance (-$50):**
- You owe others $50
- You paid less than your share
- You should pay money

**Zero Balance ($0):**
- All settled up!
- You paid exactly your share

### Simplified Debts:

The app uses a smart algorithm to minimize transactions:

**Example:**
```
Without optimization:
- Alice owes Bob $50
- Bob owes Charlie $50
Total: 2 transactions

With optimization:
- Alice pays Charlie $50 directly
Total: 1 transaction
```

---

## 📱 Common Workflows

### Workflow 1: Roommate Expenses
1. Create group "Apartment 4B"
2. Add all roommates (get their User IDs)
3. Add monthly expenses:
   - Rent (percentage split by room size)
   - Utilities (equal split)
   - Groceries (equal split)
4. Check balances at end of month
5. Use suggested settlements to pay up

### Workflow 2: Trip with Friends
1. Create group "Europe Trip 2024"
2. Add all travelers
3. Add expenses as they happen:
   - Hotels (equal split)
   - Meals (equal split)
   - Activities (exact split if some skip)
4. Check balances daily
5. Settle up at end of trip

### Workflow 3: Shared Shopping
1. Create group "Weekly Groceries"
2. Add household members
3. Add shopping expenses (equal split)
4. Record settlements when paid back
5. Keep running balance

---

## ⚠️ Important Notes

### User IDs:
- Each user has a unique numeric ID
- Find yours by clicking your name
- Share your ID to be added to groups
- You cannot change your User ID

### Permissions:
- **Group Admin**: Can add/remove members, delete group
- **Group Member**: Can add expenses, view balances
- Only admins can manage group membership

### Data Accuracy:
- All amounts use 2 decimal places
- Rounding is handled automatically
- Splits always sum exactly to expense amount
- Balances update in real-time

### Settlements:
- Recording a settlement doesn't delete expenses
- It adjusts the balance calculations
- You can record partial payments
- Settlement history is preserved

---

## 🐛 Troubleshooting

### Can't add member:
- Make sure you have their correct User ID
- They must have an account
- You must be a group admin

### Expense won't create:
- Check all required fields are filled
- For EXACT: amounts must sum to total
- For PERCENTAGE: percentages must sum to 100%
- At least one participant required

### Balances seem wrong:
- Check all expenses are recorded
- Verify split types are correct
- Make sure settlements are recorded
- Refresh the page

### Can't see a group:
- Make sure you're a member
- Group might be deleted
- Check you're logged in

---

## 🎓 Example Scenarios

### Scenario 1: Dinner Bill
**Situation:** 3 friends go to dinner, bill is $90

**Steps:**
1. Create expense: "Dinner at Joe's"
2. Amount: 90
3. Split Type: Equal
4. Select all 3 friends
5. Result: Each owes $30

### Scenario 2: Unequal Shopping
**Situation:** Bought groceries, but one person got extra items

**Steps:**
1. Create expense: "Groceries"
2. Amount: 100
3. Split Type: Exact
4. Person A: $40
5. Person B: $60
6. Result: A owes $40, B owes $60

### Scenario 3: Rent by Room Size
**Situation:** 3 roommates, different room sizes

**Steps:**
1. Create expense: "Monthly Rent"
2. Amount: 1500
3. Split Type: Percentage
4. Large room: 50%
5. Medium room: 30%
6. Small room: 20%
7. Result: $750, $450, $300

---

## 🚀 Advanced Features

### Debt Optimization:
- Automatically calculates minimum transactions
- Uses greedy algorithm
- Handles complex multi-person debts
- Updates as expenses are added

### Multiple Groups:
- Be in unlimited groups
- Each group has independent balances
- Same people can be in multiple groups
- Balances don't cross groups

### Settlement Tracking:
- Full history of all payments
- See who paid whom and when
- Notes for payment method
- Balances update automatically

---

## 📊 Best Practices

### For Accuracy:
✅ Add expenses immediately
✅ Use descriptive names
✅ Add notes for clarity
✅ Record settlements promptly
✅ Check balances regularly

### For Organization:
✅ Use categories consistently
✅ Create separate groups for different purposes
✅ Keep group names clear
✅ Add all members upfront

### For Fairness:
✅ Discuss split types beforehand
✅ Be transparent about expenses
✅ Settle up regularly
✅ Use suggested settlements

---

**Happy splitting!** 💰✨
