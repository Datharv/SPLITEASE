package com.splitease.repository;

import com.splitease.entity.ExpenseSplit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseSplitRepository extends JpaRepository<ExpenseSplit, Long> {
    
    List<ExpenseSplit> findByExpenseId(Long expenseId);
    
    List<ExpenseSplit> findByUserId(Long userId);
    
    @Query("SELECT es FROM ExpenseSplit es WHERE es.expense.group.id = :groupId")
    List<ExpenseSplit> findByGroupId(@Param("groupId") Long groupId);
    
    @Query("SELECT es FROM ExpenseSplit es WHERE es.expense.group.id = :groupId AND es.user.id = :userId")
    List<ExpenseSplit> findByGroupIdAndUserId(@Param("groupId") Long groupId, @Param("userId") Long userId);
}
