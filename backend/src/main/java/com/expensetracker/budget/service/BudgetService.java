package com.expensetracker.budget.service;

import com.expensetracker.budget.dto.BudgetResponse;
import com.expensetracker.budget.dto.CreateBudgetRequest;
import com.expensetracker.budget.entity.Budget;
import com.expensetracker.budget.repository.BudgetRepository;

import com.expensetracker.category.entity.Category;
import com.expensetracker.category.repository.CategoryRepository;

import com.expensetracker.exception.DuplicateBudgetException;
import com.expensetracker.exception.ResourceNotFoundException;

import com.expensetracker.user.entity.User;
import com.expensetracker.user.service.UserService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final UserService userService;

    public BudgetResponse create(
            CreateBudgetRequest request) {

        User user = userService.getCurrentUser();

        if (budgetRepository
                .existsByUserIdAndCategoryIdAndMonthAndYear(
                        user.getId(),
                        request.categoryId(),
                        request.month(),
                        request.year())) {

            throw new DuplicateBudgetException(
                    "Budget already exists for this category and month");
        }

        Category category =
                categoryRepository.findById(
                                request.categoryId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Category not found"));

        Budget budget = Budget.builder()
                .monthlyLimit(request.monthlyLimit())
                .month(request.month())
                .year(request.year())
                .user(user)
                .category(category)
                .build();

        return map(
                budgetRepository.save(budget));
    }

    public List<BudgetResponse> getAll() {

        User user = userService.getCurrentUser();

        return budgetRepository
                .findByUserId(user.getId())
                .stream()
                .map(this::map)
                .toList();
    }

    private BudgetResponse map(
            Budget budget) {

        return new BudgetResponse(
                budget.getId(),
                budget.getCategory().getId(),
                budget.getCategory().getName(),
                budget.getMonthlyLimit(),
                budget.getMonth(),
                budget.getYear()
        );
    }
}