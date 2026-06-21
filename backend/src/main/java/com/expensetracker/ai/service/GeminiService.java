package com.expensetracker.ai.service;

import com.expensetracker.ai.dto.GeminiRequest;
import com.expensetracker.ai.dto.GeminiResponse;
import com.expensetracker.ai.dto.ParsedExpenseResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.expensetracker.category.entity.Category;
import com.expensetracker.category.repository.CategoryRepository;
import com.expensetracker.expense.entity.Expense;
import com.expensetracker.expense.entity.PaymentMethod;
import com.expensetracker.expense.dto.ExpenseResponse;
import com.expensetracker.expense.repository.ExpenseRepository;
import com.expensetracker.user.entity.User;
import com.expensetracker.user.service.UserService;
import com.expensetracker.exception.ResourceNotFoundException;

import com.expensetracker.expense.entity.Expense;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;
import java.util.stream.Collectors;

import java.time.LocalDate;
import java.util.List;

import com.expensetracker.budget.entity.Budget;
import com.expensetracker.budget.repository.BudgetRepository;

import java.time.YearMonth;

@Service
@RequiredArgsConstructor
public class GeminiService {

    private final WebClient geminiWebClient;
    private final ObjectMapper objectMapper;
    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;
    private final UserService userService;
    private final BudgetRepository budgetRepository;

    @Value("${gemini.model}")
    private String model;

    public String testConnection() {
        return "Gemini Service Ready";
    }

    public String categorizeExpense(String description) {

        String prompt = """
                Categorize the expense into ONLY one category.

                Categories:
                Food
                Transport
                Shopping
                Bills
                Entertainment
                Health
                Education
                Travel
                Other

                Expense:
                %s

                Return only category name.
                """.formatted(description);

        GeminiRequest request =
                new GeminiRequest(
                        List.of(
                                new GeminiRequest.Content(
                                        List.of(
                                                new GeminiRequest.Part(prompt)
                                        )
                                )
                        )
                );

        GeminiResponse response =
                geminiWebClient
                        .post()
                        .uri("/v1beta/models/"
                                + model
                                + ":generateContent")
                        .bodyValue(request)
                        .retrieve()
                        .bodyToMono(GeminiResponse.class)
                        .block();

        if (response == null ||
                response.candidates() == null ||
                response.candidates().isEmpty()) {

            return "Other";
        }

        return response.candidates()
                .getFirst()
                .content()
                .parts()
                .getFirst()
                .text()
                .trim();
    }

    public String parseExpense(String text) {

        String prompt = """
                Today's date is %s.

                Extract expense information.

                Return ONLY valid JSON.

                {
                  "amount": number,
                  "description": "",
                  "merchant": "",
                  "category": "Food",
                  "expenseDate": "YYYY-MM-DD",
                  "paymentMethod": "CASH"
                }

                Category MUST be one of:

                Food
                Transport
                Shopping
                Bills
                Entertainment
                Health
                Education
                Travel
                Other

                Rules:
                - Return JSON only
                - No markdown
                - No explanation
                - paymentMethod must be one of:
                  CASH, UPI, CARD, NET_BANKING

                Text:
                %s
                """.formatted(
                LocalDate.now(),
                text
        );

        GeminiRequest request =
                new GeminiRequest(
                        List.of(
                                new GeminiRequest.Content(
                                        List.of(
                                                new GeminiRequest.Part(prompt)
                                        )
                                )
                        )
                );

        GeminiResponse response =
                geminiWebClient
                        .post()
                        .uri("/v1beta/models/"
                                + model
                                + ":generateContent")
                        .bodyValue(request)
                        .retrieve()
                        .bodyToMono(GeminiResponse.class)
                        .block();

        if (response == null ||
                response.candidates() == null ||
                response.candidates().isEmpty()) {

            throw new RuntimeException(
                    "Failed to parse expense");
        }

        return response.candidates()
                .getFirst()
                .content()
                .parts()
                .getFirst()
                .text()
                .trim();
    }

    public ParsedExpenseResponse parseExpenseObject(
            String text) {

        String json = parseExpense(text);

        System.out.println("========== RAW GEMINI ==========");
        System.out.println(json);
        System.out.println("================================");

        try {

            json = json
                    .replace("```json", "")
                    .replace("```", "")
                    .trim();

            return objectMapper.readValue(
                    json,
                    ParsedExpenseResponse.class
            );

        } catch (Exception e) {

            e.printStackTrace();

            throw new RuntimeException(
                    "Failed to parse AI response: "
                            + e.getMessage()
            );
        }
    }

    public ExpenseResponse saveExpenseFromText(
            String text) {

        ParsedExpenseResponse parsed =
                parseExpenseObject(text);

        User user =
                userService.getCurrentUser();

        Category category =
                categoryRepository
                        .findByNameIgnoreCase(
                                parsed.category())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Category not found"));

        Expense expense =
                Expense.builder()
                        .amount(parsed.amount())
                        .description(parsed.description())
                        .merchant(parsed.merchant())
                        .expenseDate(parsed.expenseDate())
                        .paymentMethod(
                                PaymentMethod.valueOf(
                                        parsed.paymentMethod()))
                        .category(category)
                        .user(user)
                        .build();

        Expense saved =
                expenseRepository.save(expense);

        return new ExpenseResponse(
                saved.getId(),
                saved.getAmount(),
                saved.getDescription(),
                saved.getMerchant(),
                saved.getExpenseDate(),
                saved.getPaymentMethod(),
                saved.getCategory().getId(),
                saved.getCategory().getName()
        );
    }

    public String generateInsights() {

        User user = userService.getCurrentUser();

        YearMonth currentMonth =
                YearMonth.now();

        LocalDate startDate =
                currentMonth.atDay(1);

        LocalDate endDate =
                currentMonth.atEndOfMonth();

        List<Expense> expenses =
                expenseRepository
                        .findByUserIdAndExpenseDateBetween(
                                user.getId(),
                                startDate,
                                endDate
                        )
                        .stream()
                        .filter(expense ->
                                expense.getCategory() != null)
                        .toList();

        if (expenses.isEmpty()) {

            return "No expenses found for this month.";
        }

        BigDecimal totalSpent =
                expenses.stream()
                        .map(Expense::getAmount)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        Map<String, BigDecimal> categoryTotals =
                expenses.stream()
                        .collect(
                                Collectors.groupingBy(
                                        expense ->

                                                expense.getCategory() != null
                                                        ? expense.getCategory().getName()
                                                        : "Uncategorized",

                                        Collectors.reducing(
                                                BigDecimal.ZERO,
                                                Expense::getAmount,
                                                BigDecimal::add
                                        )
                                )
                        );

        StringBuilder summary =
                new StringBuilder();

        summary.append(
                "Monthly Expense Summary\n");

        summary.append(
                        "Total Spending: ₹")
                .append(totalSpent)
                .append("\n");

        summary.append(
                "Category Breakdown:\n");

        categoryTotals.forEach(
                (category, amount) ->

                        summary.append(category)
                                .append(": ₹")
                                .append(amount)
                                .append("\n")
        );

        String prompt = """
            You are a financial advisor.

            Analyze this spending data.

            Give:
            1. Spending pattern
            2. Biggest category
            3. Budget suggestions
            4. Savings advice

            Summary:

            %s
            """.formatted(summary);

        GeminiRequest request =
                new GeminiRequest(
                        List.of(
                                new GeminiRequest.Content(
                                        List.of(
                                                new GeminiRequest.Part(
                                                        prompt
                                                )
                                        )
                                )
                        )
                );

        GeminiResponse response =
                geminiWebClient
                        .post()
                        .uri(
                                "/v1beta/models/"
                                        + model
                                        + ":generateContent"
                        )
                        .bodyValue(request)
                        .retrieve()
                        .bodyToMono(
                                GeminiResponse.class
                        )
                        .block();

        if (response == null ||
                response.candidates() == null ||
                response.candidates().isEmpty()) {

            return "Unable to generate insights.";
        }

        return response.candidates()
                .getFirst()
                .content()
                .parts()
                .getFirst()
                .text();
    }

    public String generateBudgetInsights() {

        User user = userService.getCurrentUser();

        YearMonth currentMonth =
                YearMonth.now();

        List<Budget> budgets =
                budgetRepository
                        .findByUserIdAndMonthAndYear(

                                user.getId(),

                                currentMonth.getMonthValue(),

                                currentMonth.getYear()
                        );

        if (budgets.isEmpty()) {

            return "No budgets configured.";
        }

        LocalDate startDate =
                currentMonth.atDay(1);

        LocalDate endDate =
                currentMonth.atEndOfMonth();

        StringBuilder summary =
                new StringBuilder();

        summary.append(
                "Budget Utilization Report\n\n"
        );

        for (Budget budget : budgets) {

            List<Expense> expenses =
                    expenseRepository
                            .findByUserIdAndCategoryIdAndExpenseDateBetween(

                                    user.getId(),

                                    budget.getCategory().getId(),

                                    startDate,

                                    endDate
                            );

            BigDecimal spent =
                    expenses.stream()
                            .map(Expense::getAmount)
                            .reduce(
                                    BigDecimal.ZERO,
                                    BigDecimal::add
                            );

            BigDecimal percentage =
                    spent.multiply(
                                    BigDecimal.valueOf(100)
                            )
                            .divide(
                                    budget.getMonthlyLimit(),
                                    2,
                                    java.math.RoundingMode.HALF_UP
                            );

            summary.append(
                            budget.getCategory()
                                    .getName())
                    .append(" Budget: ₹")
                    .append(
                            budget.getMonthlyLimit())
                    .append(", Spent: ₹")
                    .append(spent)
                    .append(", Usage: ")
                    .append(percentage)
                    .append("%\n");
        }

        String prompt = """
            You are a personal finance advisor.

            Analyze these budget usages.

            Tell:
            1. Categories nearing budget limit
            2. Categories likely to exceed budget
            3. Savings suggestions
            4. Financial advice

            Data:

            %s
            """.formatted(summary);

        GeminiRequest request =
                new GeminiRequest(
                        List.of(
                                new GeminiRequest.Content(
                                        List.of(
                                                new GeminiRequest.Part(
                                                        prompt
                                                )
                                        )
                                )
                        )
                );

        GeminiResponse response =
                geminiWebClient
                        .post()
                        .uri(
                                "/v1beta/models/"
                                        + model
                                        + ":generateContent"
                        )
                        .bodyValue(request)
                        .retrieve()
                        .bodyToMono(
                                GeminiResponse.class
                        )
                        .block();

        if (response == null ||
                response.candidates() == null ||
                response.candidates().isEmpty()) {

            return "Unable to generate budget insights.";
        }

        return response.candidates()
                .getFirst()
                .content()
                .parts()
                .getFirst()
                .text();
    }

    public String financialChat(
            String question) {

        User user =
                userService.getCurrentUser();

        List<Expense> expenses =
                expenseRepository.findByUserId(
                        user.getId(),
                        org.springframework.data.domain.Pageable.unpaged()
                ).getContent();

        StringBuilder context =
                new StringBuilder();

        context.append(
                "User Expense Data:\n");

        for (Expense expense : expenses) {

            context.append(
                            expense.getDescription())
                    .append(" | ")
                    .append(expense.getAmount())
                    .append(" | ")
                    .append(
                            expense.getCategory() != null
                                    ? expense.getCategory().getName()
                                    : "Uncategorized"
                    )
                    .append(" | ")
                    .append(
                            expense.getPaymentMethod())
                    .append("\n");
        }

        String prompt = """
            You are a financial assistant.

            Use ONLY the data provided.

            Data:

            %s

            Question:

            %s
            """.formatted(
                context,
                question
        );

        GeminiRequest request =
                new GeminiRequest(
                        List.of(
                                new GeminiRequest.Content(
                                        List.of(
                                                new GeminiRequest.Part(
                                                        prompt
                                                )
                                        )
                                )
                        )
                );

        GeminiResponse response =
                geminiWebClient
                        .post()
                        .uri(
                                "/v1beta/models/"
                                        + model
                                        + ":generateContent"
                        )
                        .bodyValue(request)
                        .retrieve()
                        .bodyToMono(
                                GeminiResponse.class
                        )
                        .block();

        if (response == null ||
                response.candidates() == null ||
                response.candidates().isEmpty()) {

            return "Unable to answer.";
        }

        return response.candidates()
                .getFirst()
                .content()
                .parts()
                .getFirst()
                .text();
    }
}