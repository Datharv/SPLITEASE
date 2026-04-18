package com.splitease.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ExpenseSplit entity representing how an expense is divided among participants.
 * Each split indicates how much a specific user owes for a particular expense.
 */
@Entity
@Table(name = "expense_splits",
    uniqueConstraints = @UniqueConstraint(columnNames = {"expense_id", "user_id"}),
    indexes = {
        @Index(name = "idx_split_expense", columnList = "expense_id"),
        @Index(name = "idx_split_user", columnList = "user_id")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseSplit {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expense_id", nullable = false)
    private Expense expense;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    /**
     * The amount this user owes for this expense.
     * For the payer, this represents what they paid minus what they owe.
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    
    /**
     * For percentage-based splits, store the percentage (0-100)
     */
    @Column(precision = 5, scale = 2)
    private BigDecimal percentage;
    
    /**
     * Whether this split has been settled/paid
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean settled = false;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ExpenseSplit)) return false;
        ExpenseSplit that = (ExpenseSplit) o;
        return id != null && id.equals(that.getId());
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
