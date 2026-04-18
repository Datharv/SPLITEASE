package com.splitease.dto.expense;

import com.splitease.enums.SplitType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseRequest {
    
    @NotNull(message = "Group ID is required")
    private Long groupId;
    
    @NotBlank(message = "Description is required")
    @Size(max = 200, message = "Description must not exceed 200 characters")
    private String description;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;
    
    @NotNull(message = "Paid by user ID is required")
    private Long paidById;
    
    @NotNull(message = "Split type is required")
    private SplitType splitType;
    
    @NotEmpty(message = "At least one participant is required")
    private List<SplitDetail> splits;
    
    private String notes;
    
    private LocalDateTime expenseDate;
    
    private String currency = "USD";
    
    private String category;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SplitDetail {
        @NotNull(message = "User ID is required")
        private Long userId;
        
        // For EXACT split type
        private BigDecimal amount;
        
        // For PERCENTAGE split type
        private BigDecimal percentage;
    }
}
