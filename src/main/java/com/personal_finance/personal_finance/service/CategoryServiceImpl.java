package com.personal_finance.personal_finance.service;


import com.personal_finance.personal_finance.dto.request.CategoryRequest;
import com.personal_finance.personal_finance.dto.CategoryResponse;
import com.personal_finance.personal_finance.entity.Category;
import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.exception.ResourceNotFoundException;
import com.personal_finance.personal_finance.exception.transaction.DuplicateResourceException;
import com.personal_finance.personal_finance.exception.transaction.ForbiddenActionException;
import com.personal_finance.personal_finance.mapper.CategoryMapper;
import com.personal_finance.personal_finance.repository.CategoryRepository;
import com.personal_finance.personal_finance.security.UserAuthHelperService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserAuthHelperService authService;


    @Override
    @PreAuthorize("isAuthenticated()")
    public List<CategoryResponse> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();

        return categories.stream()
                .map(CategoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Category getCategoryById(Long id) {
        return categoryRepository.findCategoryById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Category not found"));
    }

    @Override
    public void saveCategory(CategoryRequest categoryRequest) {
        categoryExists(categoryRequest.name());

        Category category = Category.builder()
                .name(categoryRequest.name())
                .build();
        categoryRepository.save(category);
    }

    @Override
    public void updateCategory(Long id, CategoryRequest categoryRequest) {
        Category oldCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));

        oldCategory.setName(categoryRequest.name());
        categoryRepository.save(oldCategory);
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
        categoryRepository.delete(category);
    }

    private void categoryExists(String categoryName) {
        if (categoryRepository.findByName(categoryName).isPresent()){
            throw new DuplicateResourceException("Category '" + categoryName + "' already exists");
        }
    }
}
