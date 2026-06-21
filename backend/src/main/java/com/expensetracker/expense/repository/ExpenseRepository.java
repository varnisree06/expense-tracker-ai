package com.expensetracker.expense.repository;

import com.expensetracker.expense.entity.Expense;
import com.expensetracker.expense.entity.PaymentMethod;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import java.time.LocalDate;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

import com.expensetracker.dashboard.dto.CategorySpendingProjection;


public interface ExpenseRepository
        extends JpaRepository<Expense, UUID> {

    Page<Expense> findByUserId(
            UUID userId,
            Pageable pageable
    );

    Page<Expense> findByUserIdAndPaymentMethod(
            UUID userId,
            PaymentMethod paymentMethod,
            Pageable pageable
    );

    Page<Expense> findByUserIdAndExpenseDateBetween(
            UUID userId,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    );

    @Query("""
SELECT COALESCE(SUM(e.amount),0)
FROM Expense e
WHERE e.user.id = :userId
AND e.expenseDate BETWEEN :startDate AND :endDate
""")
    BigDecimal getTotalSpentBetweenDates(
            @Param("userId")
            UUID userId,

            @Param("startDate")
            LocalDate startDate,

            @Param("endDate")
            LocalDate endDate
    );

    @Query("""
SELECT
c.name as category,
COALESCE(SUM(e.amount),0) as amount
FROM Expense e
JOIN e.category c
WHERE e.user.id = :userId
AND e.expenseDate BETWEEN :startDate AND :endDate
GROUP BY c.name
ORDER BY amount DESC
""")
    List<CategorySpendingProjection>
    getCategorySpending(

            @Param("userId")
            UUID userId,

            @Param("startDate")
            LocalDate startDate,

            @Param("endDate")
            LocalDate endDate
    );

    List<Expense> findByUserIdAndExpenseDateBetween(
            UUID userId,
            LocalDate startDate,
            LocalDate endDate
    );

    List<Expense> findByUserIdAndCategoryIdAndExpenseDateBetween(
            UUID userId,
            UUID categoryId,
            LocalDate startDate,
            LocalDate endDate
    );
}