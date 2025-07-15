package com.personal_finance.personal_finance.controller;


import com.personal_finance.personal_finance.dto.ApiResponse;
import com.personal_finance.personal_finance.dto.request.CategoryRequest;
import com.personal_finance.personal_finance.dto.CategoryResponse;
import com.personal_finance.personal_finance.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllCategories() {
<<<<<<< HEAD
        List<CategoryResponse> categories = categoryService.getAllCategories();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "Categories list", categories));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Object>> createCategory(@Valid @RequestBody CategoryRequest categoryRequest) {
         categoryService.saveCategory(categoryRequest);
         return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, "Category created successfully", null));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest categoryRequest) {
        categoryService.updateCategory(id, categoryRequest);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "Category updated successfully", null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(new ApiResponse<>(true, "Category deleted successfully", null));
=======
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(
                true,
                "Categories retrieved successfully",
                categoryService.getAllCategories()
        ));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createCategory(@Valid @RequestBody CategoryRequest categoryRequest) {
         categoryService.saveCategory(categoryRequest);
         return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, "Category created successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>>  updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest categoryRequest) {
        categoryService.updateCategory(id, categoryRequest);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "Category updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>>  deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "Category deleted successfully"));
>>>>>>> 5941a44 (feat(controllers): update rest endpoints to use standard response body)
    }
}
