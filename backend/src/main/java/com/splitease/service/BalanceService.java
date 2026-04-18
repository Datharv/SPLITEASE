package com.splitease.service;

import com.splitease.dto.balance.BalanceResponse;
import com.splitease.entity.Expense;
import com.splitease.entity.ExpenseSplit;
import com.splitease.entity.Settlement;
import com.splitease.entity.User;
import com.splitease.exception.ResourceNotFoundException;
import com.splitease.repository.ExpenseRepository;
import com.splitease.repository.ExpenseSplitRepository;
import com.splitease.repository.GroupRepository;
import com.splitease.repository.SettlementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service responsible for calculating balances and optimizing debt settlements.
 * 
 * ALGORITHM EXPLANATION:
 * 1. Calculate net balance for each user (what they paid - what they owe)
 * 2. Separate users into creditors (positive balance) and debtors (negative balance)
 * 3. Use greedy algorithm to minimize number of transactions:
 *    - Sort creditors and debtors by absolute balance (descending)
 *    - Match largest debtor with largest creditor
 *    - Settle as much as possible between them
 *    - Continue until all debts are settled
 * 
 * This approach reduces O(n²) transactions to O(n) in most cases.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BalanceService {
    
    private final GroupRepository groupRepository;
    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository expenseSplitRepository;
    private final SettlementRepository settlementRepository;
    
    /**
     * Calculate complete balance information for a group including simplified debts.
     */
    @Transactional(readOnly = true)
    public BalanceResponse calculateGroupBalance(Long groupId) {
        log.debug("Calculating balance for group: {}", groupId);
        
        var group = groupRepository.findById(groupId)
            .orElseThrow(() -> new ResourceNotFoundException("Group not found with id: " + groupId));
        
        // Step 1: Calculate net balance for each user
        Map<Long, UserBalanceData> userBalances = calculateUserBalances(groupId);
        
        // Step 2: Apply settlements to adjust balances
        applySettlements(groupId, userBalances);
        
        // Step 3: Simplify debts using greedy algorithm
        List<BalanceResponse.SimplifiedDebt> simplifiedDebts = simplifyDebts(userBalances);
        
        // Step 4: Build response
        List<BalanceResponse.UserBalance> userBalanceList = userBalances.values().stream()
            .map(data -> BalanceResponse.UserBalance.builder()
                .userId(data.userId)
                .userName(data.userName)
                .totalPaid(data.totalPaid)
                .totalOwed(data.totalOwed)
                .netBalance(data.netBalance)
                .build())
            .sorted(Comparator.comparing(BalanceResponse.UserBalance::getUserName))
            .collect(Collectors.toList());
        
        return BalanceResponse.builder()
            .groupId(groupId)
            .groupName(group.getName())
            .userBalances(userBalanceList)
            .simplifiedDebts(simplifiedDebts)
            .build();
    }
    
    /**
     * Calculate net balance for each user in the group.
     * Net balance = Total paid - Total owed
     */
    private Map<Long, UserBalanceData> calculateUserBalances(Long groupId) {
        Map<Long, UserBalanceData> balances = new HashMap<>();
        
        List<Expense> expenses = expenseRepository.findByGroupId(groupId);
        
        for (Expense expense : expenses) {
            User payer = expense.getPaidBy();
            
            // Initialize payer if not exists
            balances.putIfAbsent(payer.getId(), new UserBalanceData(
                payer.getId(), 
                payer.getFullName() != null ? payer.getFullName() : payer.getUsername()
            ));
            
            // Add to payer's total paid
            UserBalanceData payerBalance = balances.get(payer.getId());
            payerBalance.totalPaid = payerBalance.totalPaid.add(expense.getAmount());
            
            // Process splits
            for (ExpenseSplit split : expense.getSplits()) {
                User participant = split.getUser();
                
                // Initialize participant if not exists
                balances.putIfAbsent(participant.getId(), new UserBalanceData(
                    participant.getId(),
                    participant.getFullName() != null ? participant.getFullName() : participant.getUsername()
                ));
                
                // Add to participant's total owed
                UserBalanceData participantBalance = balances.get(participant.getId());
                participantBalance.totalOwed = participantBalance.totalOwed.add(split.getAmount());
            }
        }
        
        // Calculate net balance for each user
        balances.values().forEach(balance -> {
            balance.netBalance = balance.totalPaid.subtract(balance.totalOwed);
        });
        
        return balances;
    }
    
    /**
     * Apply settlements to adjust user balances.
     * Settlement reduces the debt between two users.
     */
    private void applySettlements(Long groupId, Map<Long, UserBalanceData> balances) {
        List<Settlement> settlements = settlementRepository.findByGroupId(groupId);
        
        for (Settlement settlement : settlements) {
            Long payerId = settlement.getPayer().getId();
            Long payeeId = settlement.getPayee().getId();
            BigDecimal amount = settlement.getAmount();
            
            // Payer's net balance increases (they paid off debt)
            if (balances.containsKey(payerId)) {
                balances.get(payerId).netBalance = balances.get(payerId).netBalance.add(amount);
            }
            
            // Payee's net balance decreases (they received payment)
            if (balances.containsKey(payeeId)) {
                balances.get(payeeId).netBalance = balances.get(payeeId).netBalance.subtract(amount);
            }
        }
    }
    
    /**
     * DEBT SIMPLIFICATION ALGORITHM
     * 
     * Uses a greedy approach to minimize the number of transactions:
     * 1. Separate users into creditors (owed money) and debtors (owe money)
     * 2. Sort both lists by absolute amount (descending)
     * 3. Match largest debtor with largest creditor
     * 4. Settle the minimum of their absolute balances
     * 5. Remove settled parties and repeat
     * 
     * Example:
     * A owes B $100, B owes C $100
     * Instead of 2 transactions, simplify to: A pays C $100 (1 transaction)
     * 
     * Time Complexity: O(n log n) due to sorting
     * Space Complexity: O(n)
     */
    private List<BalanceResponse.SimplifiedDebt> simplifyDebts(Map<Long, UserBalanceData> balances) {
        List<BalanceResponse.SimplifiedDebt> simplifiedDebts = new ArrayList<>();
        
        // Separate creditors (positive balance) and debtors (negative balance)
        PriorityQueue<UserBalanceData> creditors = new PriorityQueue<>(
            (a, b) -> b.netBalance.compareTo(a.netBalance) // Max heap
        );
        
        PriorityQueue<UserBalanceData> debtors = new PriorityQueue<>(
            (a, b) -> a.netBalance.compareTo(b.netBalance) // Min heap
        );
        
        for (UserBalanceData balance : balances.values()) {
            // Only consider non-zero balances (with tolerance for floating point)
            if (balance.netBalance.abs().compareTo(new BigDecimal("0.01")) > 0) {
                if (balance.netBalance.compareTo(BigDecimal.ZERO) > 0) {
                    creditors.offer(balance.copy());
                } else {
                    debtors.offer(balance.copy());
                }
            }
        }
        
        // Greedy matching: pair largest creditor with largest debtor
        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            UserBalanceData creditor = creditors.poll();
            UserBalanceData debtor = debtors.poll();
            
            // Amount to settle is minimum of creditor's credit and debtor's debt
            BigDecimal settleAmount = creditor.netBalance.min(debtor.netBalance.abs());
            
            // Create simplified debt record
            simplifiedDebts.add(BalanceResponse.SimplifiedDebt.builder()
                .fromUserId(debtor.userId)
                .fromUserName(debtor.userName)
                .toUserId(creditor.userId)
                .toUserName(creditor.userName)
                .amount(settleAmount.setScale(2, RoundingMode.HALF_UP))
                .build());
            
            // Update balances
            creditor.netBalance = creditor.netBalance.subtract(settleAmount);
            debtor.netBalance = debtor.netBalance.add(settleAmount);
            
            // Re-add to queues if balance is not settled (with tolerance)
            if (creditor.netBalance.compareTo(new BigDecimal("0.01")) > 0) {
                creditors.offer(creditor);
            }
            
            if (debtor.netBalance.compareTo(new BigDecimal("-0.01")) < 0) {
                debtors.offer(debtor);
            }
        }
        
        log.debug("Simplified {} debts into {} transactions", 
            balances.size(), simplifiedDebts.size());
        
        return simplifiedDebts;
    }
    
    /**
     * Internal class to hold user balance data during calculations.
     */
    private static class UserBalanceData {
        Long userId;
        String userName;
        BigDecimal totalPaid = BigDecimal.ZERO;
        BigDecimal totalOwed = BigDecimal.ZERO;
        BigDecimal netBalance = BigDecimal.ZERO;
        
        UserBalanceData(Long userId, String userName) {
            this.userId = userId;
            this.userName = userName;
        }
        
        UserBalanceData copy() {
            UserBalanceData copy = new UserBalanceData(userId, userName);
            copy.totalPaid = this.totalPaid;
            copy.totalOwed = this.totalOwed;
            copy.netBalance = this.netBalance;
            return copy;
        }
    }
}
