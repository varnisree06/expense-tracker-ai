package com.expensetracker.category.repository;

import com.expensetracker.category.entity.Category;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

import java.util.Optional;

public interface CategoryRepository
        extends JpaRepository<Category, UUID> {

    List<Category> findByUserId(UUID userId);

    List<Category> findByUserIsNull();

    Optional<Category> findByNameIgnoreCase(
            String name
    );

    Optional<Category> findByNameAndUserId(
            String name,
            UUID userId);



}