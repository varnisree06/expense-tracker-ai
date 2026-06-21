package com.expensetracker.dashboard.service;

import com.expensetracker.budget.repository.BudgetRepository;
import com.expensetracker.dashboard.dto.*;
import com.expensetracker.expense.repository.ExpenseRepository;
import com.expensetracker.user.entity.User;
import com.expensetracker.user.service.UserService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.time.LocalDate;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ExpenseRepository expenseRepository;
    private final BudgetRepository budgetRepository;
    private final UserService userService;

    public DashboardResponse getDashboard() {

        User user = userService.getCurrentUser();

        LocalDate now = LocalDate.now();

        LocalDate startDate =
                now.withDayOfMonth(1);

        LocalDate endDate =
                now.withDayOfMonth(
                        now.lengthOfMonth());

        BigDecimal totalSpent =
                expenseRepository
                        .getTotalSpentBetweenDates(
                                user.getId(),
                                startDate,
                                endDate);

        BigDecimal totalBudget =
                budgetRepository
                        .getTotalBudget(
                                user.getId(),
                                now.getMonthValue(),
                                now.getYear());

        double utilization = 0.0;

        if (totalBudget.compareTo(
                BigDecimal.ZERO) > 0) {

            utilization =
                    totalSpent
                            .multiply(
                                    BigDecimal.valueOf(
                                            100))
                            .divide(
                                    totalBudget,
                                    2,
                                    RoundingMode.HALF_UP)
                            .doubleValue();
        }

        List<CategorySpendingProjection>
                spendingData =
                expenseRepository
                        .getCategorySpending(
                                user.getId(),
                                startDate,
                                endDate);

        String topCategory =
                spendingData.isEmpty()
                        ? "N/A"
                        : spendingData
                        .getFirst()
                        .getCategory();

        List<CategorySpendingResponse>
                breakdown =
                spendingData.stream()
                        .map(item ->
                                new CategorySpendingResponse(
                                        item.getCategory(),
                                        item.getAmount()))
                        .toList();

        return new DashboardResponse(

                totalSpent,

                totalBudget,

                utilization,

                topCategory,

                breakdown
        );
    }
}