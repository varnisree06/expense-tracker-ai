package com.expensetracker.dashboard.dto;

import java.math.BigDecimal;

public record CategorySpendingResponse(

        String category,

        BigDecimal amount

) {
}