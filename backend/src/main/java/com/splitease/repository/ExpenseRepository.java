package com.splitease.repository;

import com.splitease.entity.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    
    Page<Expense> findByGroupId(Long groupId, Pageable pageable);
    
    List<Expense> findByGroupId(Long groupId);
    
    @Query("SELECT e FROM Expense e WHERE e.group.id = :groupId AND e.expenseDate BETWEEN :startDate AND :endDate")
    List<Expense> findByGroupIdAndDateRange(
        @Param("groupId") Long groupId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT e FROM Expense e JOIN e.splits s WHERE s.user.id = :userId")
    Page<Expense> findExpensesByUserId(@Param("userId") Long userId, Pageable pageable);
    
    List<Expense> findByPaidById(Long userId);
}
