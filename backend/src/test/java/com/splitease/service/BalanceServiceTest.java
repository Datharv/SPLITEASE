package com.splitease.service;

import com.splitease.dto.balance.BalanceResponse;
import com.splitease.entity.*;
import com.splitease.enums.SplitType;
import com.splitease.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BalanceService - focusing on debt simplification algorithm.
 */
@ExtendWith(MockitoExtension.class)
class BalanceServiceTest {
    
    @Mock
    private GroupRepository groupRepository;
    
    @Mock
    private ExpenseRepository expenseRepository;
    
    @Mock
    private ExpenseSplitRepository expenseSplitRepository;
    
    @Mock
    private SettlementRepository settlementRepository;
    
    @InjectMocks
    private BalanceService balanceService;
    
    private Group testGroup;
    private User user1, user2, user3;
    
    @BeforeEach
    void setUp() {
        user1 = User.builder().id(1L).username("alice").fullName("Alice").build();
        user2 = User.builder().id(2L).username("bob").fullName("Bob").build();
        user3 = User.builder().id(3L).username("charlie").fullName("Charlie").build();
        
        testGroup = Group.builder()
            .id(1L)
            .name("Test Group")
            .createdBy(user1)
            .build();
    }
    
    @Test
    void testSimpleDebtCalculation() {
        // Scenario: Alice paid $100, split equally between Alice and Bob
        // Expected: Bob owes Alice $50
        
        Expense expense = createExpense(user1, new BigDecimal("100"));
        ExpenseSplit split1 = createSplit(expense, user1, new BigDecimal("50"));
        ExpenseSplit split2 = createSplit(expense, user2, new BigDecimal("50"));
        expense.setSplits(new HashSet<>(Arrays.asList(split1, split2)));
        
        when(groupRepository.findById(1L)).thenReturn(Optional.of(testGroup));
        when(expenseRepository.findByGroupId(1L)).thenReturn(Collections.singletonList(expense));
        when(settlementRepository.findByGroupId(1L)).thenReturn(Collections.emptyList());
        
        BalanceResponse response = balanceService.calculateGroupBalance(1L);
        
        assertNotNull(response);
        assertEquals(2, response.getUserBalances().size());
        assertEquals(1, response.getSimplifiedDebts().size());
        
        BalanceResponse.SimplifiedDebt debt = response.getSimplifiedDebts().get(0);
        assertEquals(user2.getId(), debt.getFromUserId());
        assertEquals(user1.getId(), debt.getToUserId());
        assertEquals(new BigDecimal("50.00"), debt.getAmount());
    }
    
    @Test
    void testDebtSimplification() {
        // Scenario: A owes B $100, B owes C $100
        // Expected: A pays C $100 directly (1 transaction instead of 2)
        
        // Expense 1: Bob paid $100, split between Alice and Bob
        Expense expense1 = createExpense(user2, new BigDecimal("100"));
        ExpenseSplit split1 = createSplit(expense1, user1, new BigDecimal("50"));
        ExpenseSplit split2 = createSplit(expense1, user2, new BigDecimal("50"));
        expense1.setSplits(new HashSet<>(Arrays.asList(split1, split2)));
        
        // Expense 2: Charlie paid $100, split between Bob and Charlie
        Expense expense2 = createExpense(user3, new BigDecimal("100"));
        ExpenseSplit split3 = createSplit(expense2, user2, new BigDecimal("50"));
        ExpenseSplit split4 = createSplit(expense2, user3, new BigDecimal("50"));
        expense2.setSplits(new HashSet<>(Arrays.asList(split3, split4)));
        
        when(groupRepository.findById(1L)).thenReturn(Optional.of(testGroup));
        when(expenseRepository.findByGroupId(1L)).thenReturn(Arrays.asList(expense1, expense2));
        when(settlementRepository.findByGroupId(1L)).thenReturn(Collections.emptyList());
        
        BalanceResponse response = balanceService.calculateGroupBalance(1L);
        
        assertNotNull(response);
        assertEquals(3, response.getUserBalances().size());
        
        // Should be simplified to 1 transaction: Alice -> Charlie
        assertEquals(1, response.getSimplifiedDebts().size());
        
        BalanceResponse.SimplifiedDebt debt = response.getSimplifiedDebts().get(0);
        assertEquals(user1.getId(), debt.getFromUserId());
        assertEquals(user3.getId(), debt.getToUserId());
        assertEquals(new BigDecimal("50.00"), debt.getAmount());
    }
    
    @Test
    void testPartialSettlement() {
        // Scenario: Alice paid $100, Bob owes $50, then Bob pays $30
        // Expected: Bob still owes $20
        
        Expense expense = createExpense(user1, new BigDecimal("100"));
        ExpenseSplit split1 = createSplit(expense, user1, new BigDecimal("50"));
        ExpenseSplit split2 = createSplit(expense, user2, new BigDecimal("50"));
        expense.setSplits(new HashSet<>(Arrays.asList(split1, split2)));
        
        Settlement settlement = Settlement.builder()
            .id(1L)
            .group(testGroup)
            .payer(user2)
            .payee(user1)
            .amount(new BigDecimal("30"))
            .settlementDate(LocalDateTime.now())
            .build();
        
        when(groupRepository.findById(1L)).thenReturn(Optional.of(testGroup));
        when(expenseRepository.findByGroupId(1L)).thenReturn(Collections.singletonList(expense));
        when(settlementRepository.findByGroupId(1L)).thenReturn(Collections.singletonList(settlement));
        
        BalanceResponse response = balanceService.calculateGroupBalance(1L);
        
        assertNotNull(response);
        assertEquals(1, response.getSimplifiedDebts().size());
        
        BalanceResponse.SimplifiedDebt debt = response.getSimplifiedDebts().get(0);
        assertEquals(new BigDecimal("20.00"), debt.getAmount());
    }
    
    private Expense createExpense(User paidBy, BigDecimal amount) {
        return Expense.builder()
            .id(new Random().nextLong())
            .group(testGroup)
            .description("Test Expense")
            .amount(amount)
            .paidBy(paidBy)
            .splitType(SplitType.EQUAL)
            .expenseDate(LocalDateTime.now())
            .splits(new HashSet<>())
            .build();
    }
    
    private ExpenseSplit createSplit(Expense expense, User user, BigDecimal amount) {
        return ExpenseSplit.builder()
            .id(new Random().nextLong())
            .expense(expense)
            .user(user)
            .amount(amount)
            .settled(false)
            .build();
    }
}
