package com.expensetracker.budget.repository;

import com.expensetracker.budget.entity.Budget;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

import java.math.BigDecimal;

public interface BudgetRepository
        extends JpaRepository<Budget, UUID> {

    List<Budget> findByUserId(UUID userId);



    boolean existsByUserIdAndCategoryIdAndMonthAndYear(
            UUID userId,
            UUID categoryId,
            Integer month,
            Integer year
    );

    Optional<Budget> findByUserIdAndCategoryIdAndMonthAndYear(
            UUID userId,
            UUID categoryId,
            Integer month,
            Integer year
    );

    @Query("""
SELECT COALESCE(SUM(b.monthlyLimit),0)
FROM Budget b
WHERE b.user.id = :userId
AND b.month = :month
AND b.year = :year
""")
    BigDecimal getTotalBudget(

            @Param("userId")
            UUID userId,

            @Param("month")
            Integer month,

            @Param("year")
            Integer year
    );

    List<Budget> findByUserIdAndMonthAndYear(
            UUID userId,
            Integer month,
            Integer year
    );
}