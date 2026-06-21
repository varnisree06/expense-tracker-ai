package com.expensetracker.dashboard.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(

        BigDecimal totalSpent,

        BigDecimal totalBudget,

        Double budgetUtilization,

        String topCategory,

        List<CategorySpendingResponse> categoryBreakdown

) {
}