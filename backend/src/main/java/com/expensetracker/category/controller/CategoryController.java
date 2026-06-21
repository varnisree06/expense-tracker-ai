package com.expensetracker.category.controller;

import com.expensetracker.category.dto.*;
import com.expensetracker.category.service.CategoryService;

import com.expensetracker.common.response.ApiResponse;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    public ApiResponse<CategoryResponse> create(

            @Valid
            @RequestBody
            CreateCategoryRequest request) {

        return new ApiResponse<>(
                true,
                "Category created",
                categoryService.create(request)
        );
    }

    @GetMapping
    public ApiResponse<List<CategoryResponse>> getAll() {

        return new ApiResponse<>(
                true,
                "Categories fetched",
                categoryService.getAll()
        );
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            @PathVariable UUID id) {

        categoryService.delete(id);

        return new ApiResponse<>(
                true,
                "Category deleted",
                null
        );
    }
}