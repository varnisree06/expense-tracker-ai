package com.expensetracker.budget.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateBudgetRequest(

        @NotNull
        UUID categoryId,

        @NotNull
        @Positive
        BigDecimal monthlyLimit,

        @NotNull
        @Min(1)
        @Max(12)
        Integer month,

        @NotNull
        @Min(2025)
        Integer year

) {
}