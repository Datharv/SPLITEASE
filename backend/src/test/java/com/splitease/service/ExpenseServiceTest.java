package com.splitease.service;

import com.splitease.dto.expense.ExpenseRequest;
import com.splitease.dto.expense.ExpenseResponse;
import com.splitease.entity.*;
import com.splitease.enums.SplitType;
import com.splitease.exception.BadRequestException;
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
 * Unit tests for ExpenseService - focusing on split calculations.
 */
@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {
    
    @Mock
    private ExpenseRepository expenseRepository;
    
    @Mock
    private ExpenseSplitRepository expenseSplitRepository;
    
    @Mock
    private GroupRepository groupRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @InjectMocks
    private ExpenseService expenseService;
    
    private Group testGroup;
    private User user1, user2, user3;
    
    @BeforeEach
    void setUp() {
        user1 = User.builder().id(1L).username("alice").build();
        user2 = User.builder().id(2L).username("bob").build();
        user3 = User.builder().id(3L).username("charlie").build();
        
        testGroup = Group.builder().id(1L).name("Test Group").createdBy(user1).build();
    }
    
    @Test
    void testEqualSplit() {
        // Test: $100 split equally among 3 people
        // Expected: $33.33, $33.33, $33.34
        
        ExpenseRequest request = new ExpenseRequest();
        request.setGroupId(1L);
        request.setDescription("Dinner");
        request.setAmount(new BigDecimal("100"));
        request.setPaidById(1L);
        request.setSplitType(SplitType.EQUAL);
        request.setSplits(Arrays.asList(
            new ExpenseRequest.SplitDetail(1L, null, null),
            new ExpenseRequest.SplitDetail(2L, null, null),
            new ExpenseRequest.SplitDetail(3L, null, null)
        ));
        
        when(groupRepository.findById(1L)).thenReturn(Optional.of(testGroup));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user1));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user2));
        when(userRepository.findById(3L)).thenReturn(Optional.of(user3));
        
        Expense savedExpense = Expense.builder()
            .id(1L)
            .group(testGroup)
            .description("Dinner")
            .amount(new BigDecimal("100"))
            .paidBy(user1)
            .splitType(SplitType.EQUAL)
            .expenseDate(LocalDateTime.now())
            .splits(new HashSet<>())
            .build();
        
        when(expenseRepository.save(any(Expense.class))).thenReturn(savedExpense);
        when(expenseSplitRepository.saveAll(any())).thenAnswer(invocation -> {
            List<ExpenseSplit> splits = invocation.getArgument(0);
            return splits;
        });
        
        ExpenseResponse response = expenseService.createExpense(request);
        
        assertNotNull(response);
        assertEquals(3, response.getSplits().size());
        
        // Verify splits sum to total
        BigDecimal totalSplit = response.getSplits().stream()
            .map(ExpenseResponse.SplitResponse::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(new BigDecimal("100"), totalSplit);
    }
    
    @Test
    void testExactSplit() {
        // Test: $100 split with exact amounts: $60, $40
        
        ExpenseRequest request = new ExpenseRequest();
        request.setGroupId(1L);
        request.setDescription("Shopping");
        request.setAmount(new BigDecimal("100"));
        request.setPaidById(1L);
        request.setSplitType(SplitType.EXACT);
        request.setSplits(Arrays.asList(
            new ExpenseRequest.SplitDetail(1L, new BigDecimal("60"), null),
            new ExpenseRequest.SplitDetail(2L, new BigDecimal("40"), null)
        ));
        
        when(groupRepository.findById(1L)).thenReturn(Optional.of(testGroup));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user1));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user2));
        
        Expense savedExpense = Expense.builder()
            .id(1L)
            .group(testGroup)
            .description("Shopping")
            .amount(new BigDecimal("100"))
            .paidBy(user1)
            .splitType(SplitType.EXACT)
            .expenseDate(LocalDateTime.now())
            .splits(new HashSet<>())
            .build();
        
        when(expenseRepository.save(any(Expense.class))).thenReturn(savedExpense);
        when(expenseSplitRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
        
        ExpenseResponse response = expenseService.createExpense(request);
        
        assertNotNull(response);
        assertEquals(2, response.getSplits().size());
    }
    
    @Test
    void testExactSplitValidationFailure() {
        // Test: Exact split amounts don't sum to total
        
        ExpenseRequest request = new ExpenseRequest();
        request.setGroupId(1L);
        request.setDescription("Shopping");
        request.setAmount(new BigDecimal("100"));
        request.setPaidById(1L);
        request.setSplitType(SplitType.EXACT);
        request.setSplits(Arrays.asList(
            new ExpenseRequest.SplitDetail(1L, new BigDecimal("60"), null),
            new ExpenseRequest.SplitDetail(2L, new BigDecimal("30"), null) // Only sums to 90
        ));
        
        when(groupRepository.findById(1L)).thenReturn(Optional.of(testGroup));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user1));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user2));
        when(expenseRepository.save(any(Expense.class))).thenReturn(new Expense());
        
        assertThrows(BadRequestException.class, () -> {
            expenseService.createExpense(request);
        });
    }
    
    @Test
    void testPercentageSplit() {
        // Test: $100 split with percentages: 60%, 40%
        
        ExpenseRequest request = new ExpenseRequest();
        request.setGroupId(1L);
        request.setDescription("Groceries");
        request.setAmount(new BigDecimal("100"));
        request.setPaidById(1L);
        request.setSplitType(SplitType.PERCENTAGE);
        request.setSplits(Arrays.asList(
            new ExpenseRequest.SplitDetail(1L, null, new BigDecimal("60")),
            new ExpenseRequest.SplitDetail(2L, null, new BigDecimal("40"))
        ));
        
        when(groupRepository.findById(1L)).thenReturn(Optional.of(testGroup));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user1));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user2));
        
        Expense savedExpense = Expense.builder()
            .id(1L)
            .group(testGroup)
            .description("Groceries")
            .amount(new BigDecimal("100"))
            .paidBy(user1)
            .splitType(SplitType.PERCENTAGE)
            .expenseDate(LocalDateTime.now())
            .splits(new HashSet<>())
            .build();
        
        when(expenseRepository.save(any(Expense.class))).thenReturn(savedExpense);
        when(expenseSplitRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
        
        ExpenseResponse response = expenseService.createExpense(request);
        
        assertNotNull(response);
        assertEquals(2, response.getSplits().size());
    }
}
