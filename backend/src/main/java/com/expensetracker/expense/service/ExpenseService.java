package com.expensetracker.expense.service;

import com.expensetracker.expense.dto.*;
import com.expensetracker.expense.entity.Expense;
import com.expensetracker.expense.repository.ExpenseRepository;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.user.entity.User;
import com.expensetracker.user.service.UserService;
import org.springframework.data.domain.*;
import com.expensetracker.expense.entity.PaymentMethod;
import java.time.LocalDate;
import com.expensetracker.ai.service.GeminiService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

import com.expensetracker.category.entity.Category;
import com.expensetracker.category.repository.CategoryRepository;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserService userService;
    private final CategoryRepository categoryRepository;
    private final GeminiService geminiService;

    public ExpenseResponse create(
            CreateExpenseRequest request) {

        User user = userService.getCurrentUser();

        Category category;

        if (request.categoryId() != null) {

            category =
                    categoryRepository.findById(
                                    request.categoryId())
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Category not found"));

        } else {

            String predictedCategory =
                    geminiService.categorizeExpense(
                            request.description());

            category =
                    categoryRepository
                            .findByNameIgnoreCase(
                                    predictedCategory)
                            .orElseGet(() ->

                                    categoryRepository
                                            .findByNameIgnoreCase(
                                                    "Other")
                                            .orElseThrow(() ->

                                                    new ResourceNotFoundException(
                                                            "Other category not found"
                                                    )
                                            )
                            );
        }

        Expense expense = Expense.builder()
                .amount(request.amount())
                .description(request.description())
                .merchant(request.merchant())
                .expenseDate(request.expenseDate())
                .paymentMethod(request.paymentMethod())
                .category(category)
                .user(user)
                .build();

        Expense saved =
                expenseRepository.save(expense);

        return map(saved);
    }

    public List<ExpenseResponse> getAll() {

        User user = userService.getCurrentUser();

        Pageable pageable =
                PageRequest.of(0, Integer.MAX_VALUE);

        return expenseRepository
                .findByUserId(user.getId(), pageable)
                .getContent()
                .stream()
                .map(this::map)
                .toList();
    }

    public ExpenseResponse getById(UUID id) {

        User user = userService.getCurrentUser();

        Expense expense =
                expenseRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Expense not found"));

        if (!expense.getUser()
                .getId()
                .equals(user.getId())) {

            throw new ResourceNotFoundException(
                    "Expense not found");
        }

        return map(expense);
    }

    public void delete(UUID id) {

        User user = userService.getCurrentUser();

        Expense expense =
                expenseRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Expense not found"));

        if (!expense.getUser()
                .getId()
                .equals(user.getId())) {

            throw new ResourceNotFoundException(
                    "Expense not found");
        }

        expenseRepository.delete(expense);
    }

    private ExpenseResponse map(
            Expense expense) {

        return new ExpenseResponse(

                expense.getId(),

                expense.getAmount(),

                expense.getDescription(),

                expense.getMerchant(),

                expense.getExpenseDate(),

                expense.getPaymentMethod(),

                expense.getCategory() != null
                        ? expense.getCategory().getId()
                        : null,

                expense.getCategory() != null
                        ? expense.getCategory().getName()
                        : null
        );
    }

    public ExpenseResponse update(
            UUID id,
            UpdateExpenseRequest request) {

        User user = userService.getCurrentUser();

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Expense not found"));

        if (!expense.getUser()
                .getId()
                .equals(user.getId())) {

            throw new ResourceNotFoundException(
                    "Expense not found");
        }

        Category category =
                categoryRepository.findById(
                                request.categoryId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Category not found"));

        expense.setAmount(request.amount());
        expense.setDescription(request.description());
        expense.setMerchant(request.merchant());
        expense.setExpenseDate(request.expenseDate());
        expense.setPaymentMethod(request.paymentMethod());
        expense.setCategory(category);

        Expense updated =
                expenseRepository.save(expense);

        return map(updated);
    }

    public ExpensePageResponse getExpenses(

            int page,
            int size,
            String sortBy,
            String sortDir,

            PaymentMethod paymentMethod,

            LocalDate startDate,
            LocalDate endDate

    ) {

        User user = userService.getCurrentUser();

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable =
                PageRequest.of(page, size, sort);

        Page<Expense> expensePage;

        if (paymentMethod != null) {

            expensePage =
                    expenseRepository
                            .findByUserIdAndPaymentMethod(
                                    user.getId(),
                                    paymentMethod,
                                    pageable);

        } else if (startDate != null &&
                endDate != null) {

            expensePage =
                    expenseRepository
                            .findByUserIdAndExpenseDateBetween(
                                    user.getId(),
                                    startDate,
                                    endDate,
                                    pageable);

        } else {

            expensePage =
                    expenseRepository
                            .findByUserId(
                                    user.getId(),
                                    pageable);
        }

        return new ExpensePageResponse(

                expensePage.getContent()
                        .stream()
                        .map(this::map)
                        .toList(),

                expensePage.getNumber(),

                expensePage.getSize(),

                expensePage.getTotalElements(),

                expensePage.getTotalPages(),

                expensePage.isFirst(),

                expensePage.isLast()
        );
    }
}