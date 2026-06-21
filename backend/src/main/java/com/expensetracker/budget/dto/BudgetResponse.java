package com.expensetracker.budget.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record BudgetResponse(

        UUID id,

        UUID categoryId,

        String categoryName,

        BigDecimal monthlyLimit,

        Integer month,

        Integer year

) {
}