package com.expensetracker.ai.controller;

import com.expensetracker.ai.dto.*;
import com.expensetracker.common.response.ApiResponse;
import com.expensetracker.ai.service.GeminiService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.expensetracker.expense.dto.ExpenseResponse;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final GeminiService geminiService;

    @GetMapping("/test")
    public ApiResponse<String> test() {

        return new ApiResponse<>(
                true,
                "AI module working",
                geminiService.testConnection()
        );
    }

    @PostMapping("/categorize")
    public ApiResponse<CategorizeResponse> categorize(

            @RequestBody
            CategorizeRequest request) {

        String category =
                geminiService.categorizeExpense(
                        request.description());

        return new ApiResponse<>(
                true,
                "Category predicted",
                new CategorizeResponse(category)
        );
    }

    @PostMapping("/parse-expense")
    public ApiResponse<ParsedExpenseResponse> parseExpense(
            @RequestBody ParseExpenseRequest request) {

        return new ApiResponse<>(
                true,
                "Expense parsed",
                geminiService.parseExpenseObject(
                        request.text()
                )
        );
    }

    @PostMapping("/save-expense")
    public ApiResponse<ExpenseResponse> saveExpense(

            @RequestBody
            SaveExpenseRequest request) {

        return new ApiResponse<>(
                true,
                "Expense created from text",
                geminiService.saveExpenseFromText(
                        request.text())
        );
    }

    @GetMapping("/insights")
    public ApiResponse<String> insights() {

        return new ApiResponse<>(
                true,
                "Insights generated",
                geminiService.generateInsights()
        );
    }

    @GetMapping("/budget-insights")
    public ApiResponse<String> budgetInsights() {

        return new ApiResponse<>(
                true,
                "Budget insights generated",
                geminiService.generateBudgetInsights()
        );
    }

    @PostMapping("/chat")
    public ApiResponse<ChatResponse> chat(

            @RequestBody
            ChatRequest request) {

        String answer =
                geminiService.financialChat(
                        request.question());

        return new ApiResponse<>(
                true,
                "AI response generated",
                new ChatResponse(answer)
        );
    }
}