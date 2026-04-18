package com.splitease.service;

import com.splitease.dto.expense.ExpenseRequest;
import com.splitease.dto.expense.ExpenseResponse;
import com.splitease.entity.Expense;
import com.splitease.entity.ExpenseSplit;
import com.splitease.entity.Group;
import com.splitease.entity.User;
import com.splitease.enums.SplitType;
import com.splitease.exception.BadRequestException;
import com.splitease.exception.ResourceNotFoundException;
import com.splitease.repository.ExpenseRepository;
import com.splitease.repository.ExpenseSplitRepository;
import com.splitease.repository.GroupRepository;
import com.splitease.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing expenses and calculating splits.
 * 
 * SPLIT CALCULATION LOGIC:
 * 1. EQUAL: Divide amount equally among all participants
 * 2. EXACT: Use specified amounts (must sum to total)
 * 3. PERCENTAGE: Calculate based on percentages (must sum to 100%)
 * 
 * Handles rounding carefully to ensure splits sum exactly to expense amount.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ExpenseService {
    
    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository expenseSplitRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    
    /**
     * Create a new expense with calculated splits.
     */
    @Transactional
    public ExpenseResponse createExpense(ExpenseRequest request) {
        log.debug("Creating expense: {}", request.getDescription());
        
        // Validate and fetch entities
        Group group = groupRepository.findById(request.getGroupId())
            .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
        
        User paidBy = userRepository.findById(request.getPaidById())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        // Validate split details based on split type
        validateSplitRequest(request);
        
        // Create expense entity
        Expense expense = Expense.builder()
            .group(group)
            .description(request.getDescription())
            .amount(request.getAmount())
            .paidBy(paidBy)
            .splitType(request.getSplitType())
            .notes(request.getNotes())
            .expenseDate(request.getExpenseDate() != null ? request.getExpenseDate() : LocalDateTime.now())
            .currency(request.getCurrency())
            .category(request.getCategory())
            .build();
        
        expense = expenseRepository.save(expense);
        
        // Calculate and create splits
        List<ExpenseSplit> splits = calculateSplits(expense, request);
        expense.getSplits().addAll(splits);
        
        log.info("Created expense {} with {} splits", expense.getId(), splits.size());
        
        return mapToResponse(expense);
    }
    
    /**
     * Calculate splits based on split type.
     * Ensures splits sum exactly to expense amount (handles rounding).
     */
    private List<ExpenseSplit> calculateSplits(Expense expense, ExpenseRequest request) {
        List<ExpenseSplit> splits = new ArrayList<>();
        
        switch (request.getSplitType()) {
            case EQUAL:
                splits = calculateEqualSplits(expense, request);
                break;
            case EXACT:
                splits = calculateExactSplits(expense, request);
                break;
            case PERCENTAGE:
                splits = calculatePercentageSplits(expense, request);
                break;
        }
        
        // Verify splits sum to expense amount
        BigDecimal totalSplit = splits.stream()
            .map(ExpenseSplit::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        if (totalSplit.compareTo(expense.getAmount()) != 0) {
            // Adjust last split to handle rounding differences
            ExpenseSplit lastSplit = splits.get(splits.size() - 1);
            BigDecimal adjustment = expense.getAmount().subtract(totalSplit);
            lastSplit.setAmount(lastSplit.getAmount().add(adjustment));
            
            log.debug("Adjusted last split by {} to match expense amount", adjustment);
        }
        
        return expenseSplitRepository.saveAll(splits);
    }
    
    /**
     * EQUAL SPLIT: Divide amount equally among all participants.
     * Example: $100 split among 3 people = $33.33, $33.33, $33.34
     */
    private List<ExpenseSplit> calculateEqualSplits(Expense expense, ExpenseRequest request) {
        List<ExpenseSplit> splits = new ArrayList<>();
        int participantCount = request.getSplits().size();
        
        // Calculate equal share (rounded down)
        BigDecimal equalShare = expense.getAmount()
            .divide(BigDecimal.valueOf(participantCount), 2, RoundingMode.DOWN);
        
        for (ExpenseRequest.SplitDetail detail : request.getSplits()) {
            User user = userRepository.findById(detail.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + detail.getUserId()));
            
            ExpenseSplit split = ExpenseSplit.builder()
                .expense(expense)
                .user(user)
                .amount(equalShare)
                .build();
            
            splits.add(split);
        }
        
        return splits;
    }
    
    /**
     * EXACT SPLIT: Use specified amounts for each participant.
     * Validates that amounts sum to expense total.
     */
    private List<ExpenseSplit> calculateExactSplits(Expense expense, ExpenseRequest request) {
        List<ExpenseSplit> splits = new ArrayList<>();
        BigDecimal totalSpecified = BigDecimal.ZERO;
        
        for (ExpenseRequest.SplitDetail detail : request.getSplits()) {
            if (detail.getAmount() == null || detail.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BadRequestException("Amount must be specified and positive for EXACT split");
            }
            
            totalSpecified = totalSpecified.add(detail.getAmount());
            
            User user = userRepository.findById(detail.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + detail.getUserId()));
            
            ExpenseSplit split = ExpenseSplit.builder()
                .expense(expense)
                .user(user)
                .amount(detail.getAmount().setScale(2, RoundingMode.HALF_UP))
                .build();
            
            splits.add(split);
        }
        
        // Validate total matches expense amount (with small tolerance for rounding)
        if (totalSpecified.subtract(expense.getAmount()).abs().compareTo(new BigDecimal("0.01")) > 0) {
            throw new BadRequestException(
                String.format("Split amounts (%.2f) must sum to expense amount (%.2f)", 
                    totalSpecified, expense.getAmount())
            );
        }
        
        return splits;
    }
    
    /**
     * PERCENTAGE SPLIT: Calculate amounts based on percentages.
     * Example: $100 with 60%, 40% = $60, $40
     * Validates that percentages sum to 100%.
     */
    private List<ExpenseSplit> calculatePercentageSplits(Expense expense, ExpenseRequest request) {
        List<ExpenseSplit> splits = new ArrayList<>();
        BigDecimal totalPercentage = BigDecimal.ZERO;
        
        for (ExpenseRequest.SplitDetail detail : request.getSplits()) {
            if (detail.getPercentage() == null || 
                detail.getPercentage().compareTo(BigDecimal.ZERO) <= 0 ||
                detail.getPercentage().compareTo(new BigDecimal("100")) > 0) {
                throw new BadRequestException("Percentage must be between 0 and 100 for PERCENTAGE split");
            }
            
            totalPercentage = totalPercentage.add(detail.getPercentage());
        }
        
        // Validate percentages sum to 100
        if (totalPercentage.compareTo(new BigDecimal("100")) != 0) {
            throw new BadRequestException(
                String.format("Percentages must sum to 100, got %.2f", totalPercentage)
            );
        }
        
        // Calculate amounts based on percentages
        for (ExpenseRequest.SplitDetail detail : request.getSplits()) {
            User user = userRepository.findById(detail.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + detail.getUserId()));
            
            BigDecimal amount = expense.getAmount()
                .multiply(detail.getPercentage())
                .divide(new BigDecimal("100"), 2, RoundingMode.DOWN);
            
            ExpenseSplit split = ExpenseSplit.builder()
                .expense(expense)
                .user(user)
                .amount(amount)
                .percentage(detail.getPercentage())
                .build();
            
            splits.add(split);
        }
        
        return splits;
    }
    
    /**
     * Validate split request based on split type.
     */
    private void validateSplitRequest(ExpenseRequest request) {
        if (request.getSplits() == null || request.getSplits().isEmpty()) {
            throw new BadRequestException("At least one participant is required");
        }
        
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Expense amount must be positive");
        }
        
        // Check for duplicate participants
        long uniqueUsers = request.getSplits().stream()
            .map(ExpenseRequest.SplitDetail::getUserId)
            .distinct()
            .count();
        
        if (uniqueUsers != request.getSplits().size()) {
            throw new BadRequestException("Duplicate participants are not allowed");
        }
    }
    
    @Transactional(readOnly = true)
    public ExpenseResponse getExpense(Long id) {
        Expense expense = expenseRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        return mapToResponse(expense);
    }
    
    @Transactional(readOnly = true)
    public Page<ExpenseResponse> getGroupExpenses(Long groupId, Pageable pageable) {
        return expenseRepository.findByGroupId(groupId, pageable)
            .map(this::mapToResponse);
    }
    
    @Transactional
    public void deleteExpense(Long id) {
        Expense expense = expenseRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        expenseRepository.delete(expense);
        log.info("Deleted expense: {}", id);
    }
    
    private ExpenseResponse mapToResponse(Expense expense) {
        List<ExpenseResponse.SplitResponse> splitResponses = expense.getSplits().stream()
            .map(split -> ExpenseResponse.SplitResponse.builder()
                .userId(split.getUser().getId())
                .userName(split.getUser().getFullName() != null ? 
                    split.getUser().getFullName() : split.getUser().getUsername())
                .amount(split.getAmount())
                .percentage(split.getPercentage())
                .settled(split.getSettled())
                .build())
            .collect(Collectors.toList());
        
        return ExpenseResponse.builder()
            .id(expense.getId())
            .groupId(expense.getGroup().getId())
            .groupName(expense.getGroup().getName())
            .description(expense.getDescription())
            .amount(expense.getAmount())
            .paidById(expense.getPaidBy().getId())
            .paidByName(expense.getPaidBy().getFullName() != null ? 
                expense.getPaidBy().getFullName() : expense.getPaidBy().getUsername())
            .splitType(expense.getSplitType())
            .notes(expense.getNotes())
            .expenseDate(expense.getExpenseDate())
            .currency(expense.getCurrency())
            .category(expense.getCategory())
            .splits(splitResponses)
            .createdAt(expense.getCreatedAt())
            .updatedAt(expense.getUpdatedAt())
            .build();
    }
}
