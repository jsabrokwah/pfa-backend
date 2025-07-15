package com.personal_finance.personal_finance.controller;


import com.personal_finance.personal_finance.dto.request.CategoryRequest;
import com.personal_finance.personal_finance.dto.CategoryResponse;
import com.personal_finance.personal_finance.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    public final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @PostMapping
    public void createCategory(@Valid @RequestBody CategoryRequest categoryRequest) {
         categoryService.saveCategory(categoryRequest);
    }

    @PutMapping("/{id}")
    public void updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest categoryRequest) {
        categoryService.updateCategory(id, categoryRequest);
    }

    @DeleteMapping("/{id}")
    public void deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
    }
}
