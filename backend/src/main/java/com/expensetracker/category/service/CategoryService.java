package com.expensetracker.category.service;

import com.expensetracker.category.dto.*;
import com.expensetracker.category.entity.Category;
import com.expensetracker.category.repository.CategoryRepository;

import com.expensetracker.exception.ResourceNotFoundException;

import com.expensetracker.user.entity.User;
import com.expensetracker.user.service.UserService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserService userService;

    public CategoryResponse create(
            CreateCategoryRequest request) {

        User user = userService.getCurrentUser();

        Category category = Category.builder()
                .name(request.name())
                .icon(request.icon())
                .color(request.color())
                .user(user)
                .build();

        return map(
                categoryRepository.save(category));
    }

    public List<CategoryResponse> getAll() {

        User user = userService.getCurrentUser();

        List<CategoryResponse> result =
                new ArrayList<>();

        categoryRepository.findByUserIsNull()
                .forEach(category ->
                        result.add(map(category)));

        categoryRepository.findByUserId(
                        user.getId())
                .forEach(category ->
                        result.add(map(category)));

        return result;
    }

    public void delete(UUID id) {

        User user = userService.getCurrentUser();

        Category category =
                categoryRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Category not found"));

        if (category.getUser() == null) {

            throw new RuntimeException(
                    "Default categories cannot be deleted");
        }

        if (!category.getUser()
                .getId()
                .equals(user.getId())) {

            throw new ResourceNotFoundException(
                    "Category not found");
        }

        categoryRepository.delete(category);
    }

    private CategoryResponse map(
            Category category) {

        return new CategoryResponse(

                category.getId(),

                category.getName(),

                category.getIcon(),

                category.getColor(),

                category.getUser() == null
        );
    }
}