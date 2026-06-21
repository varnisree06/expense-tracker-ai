package com.expensetracker.dashboard.dto;

import java.math.BigDecimal;

public interface CategorySpendingProjection {

    String getCategory();

    BigDecimal getAmount();
}