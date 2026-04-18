package com.splitease.dto.expense;

import com.splitease.enums.SplitType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseResponse {
    private Long id;
    private Long groupId;
    private String groupName;
    private String description;
    private BigDecimal amount;
    private Long paidById;
    private String paidByName;
    private SplitType splitType;
    private String notes;
    private LocalDateTime expenseDate;
    private String currency;
    private String category;
    private List<SplitResponse> splits;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SplitResponse {
        private Long userId;
        private String userName;
        private BigDecimal amount;
        private BigDecimal percentage;
        private Boolean settled;
    }
}
