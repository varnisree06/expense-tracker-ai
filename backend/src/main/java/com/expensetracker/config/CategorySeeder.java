package com.expensetracker.config;

import com.expensetracker.category.entity.Category;
import com.expensetracker.category.repository.CategoryRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CategorySeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    @Override
    public void run(String... args) {

        if (categoryRepository.count() > 0) {
            return;
        }

        List<String> defaults = List.of(
                "Food",
                "Transport",
                "Bills",
                "Shopping",
                "Entertainment",
                "Health",
                "Education",
                "Travel",
                "Other"
        );

        defaults.forEach(name -> {

            Category category =
                    Category.builder()
                            .name(name)
                            .build();

            categoryRepository.save(category);
        });
    }
}