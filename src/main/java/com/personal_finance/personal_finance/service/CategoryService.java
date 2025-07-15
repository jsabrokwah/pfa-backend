package com.personal_finance.personal_finance.service;

import com.personal_finance.personal_finance.dto.request.CategoryRequest;
import com.personal_finance.personal_finance.dto.CategoryResponse;
import com.personal_finance.personal_finance.entity.Category;

import java.util.List;

public interface CategoryService {
    List<CategoryResponse> getAllCategories();
    void saveCategory(CategoryRequest categoryRequest);
    void updateCategory(Long id,CategoryRequest categoryRequest);
    void deleteCategory(Long id);
    Category getCategoryById(Long id);
}
