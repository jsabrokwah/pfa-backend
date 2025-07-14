package com.personal_finance.personal_finance.controller.transaction;

import com.personal_finance.personal_finance.dto.transaction.request.CategoryRequest;
import com.personal_finance.personal_finance.dto.transaction.response.CategoryResponse;
import com.personal_finance.personal_finance.dto.transaction.response.CustomApiResponse;
import com.personal_finance.personal_finance.service.transaction.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping()
    public ResponseEntity<CustomApiResponse<CategoryResponse>> createCategory(@Valid @RequestBody CategoryRequest categoryDto) {

        CustomApiResponse<CategoryResponse> createdCategory = categoryService.createCategory(categoryDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdCategory);
    }

    @GetMapping()
    public ResponseEntity<CustomApiResponse<List<CategoryResponse>>> getCategories() {
        CustomApiResponse<List<CategoryResponse>> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }
}
