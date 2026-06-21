package com.expensetracker.ai.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ParsedExpenseResponse(

        BigDecimal amount,
        String description,
        String merchant,
        String category,
        LocalDate expenseDate,
        String paymentMethod

) {
}