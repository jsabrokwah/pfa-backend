package com.personal_finance.personal_finance.services.impl;


import com.personal_finance.personal_finance.dto.CategoryRequest;
import com.personal_finance.personal_finance.dto.CategoryResponse;
import com.personal_finance.personal_finance.entities.Category;
import com.personal_finance.personal_finance.exceptions.ResourceNotFound;
import com.personal_finance.personal_finance.mappers.CategoryMapper;
import com.personal_finance.personal_finance.repositories.CategoryRepository;
import com.personal_finance.personal_finance.services.CategoryService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }


    @Override
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(CategoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Category getCategoryById(Long id) {
        return categoryRepository.findCategoryById(id)
                .orElseThrow(()-> new ResourceNotFound("Category not found"));
    }

    @Override
    public void saveCategory(CategoryRequest categoryRequest) {
        Category category = Category.builder()
                .name(categoryRequest.name())
                .build();
        categoryRepository.save(category);
    }

    @Override
    public void updateCategory(Long id, CategoryRequest categoryRequest) {
        Category oldCategory = getCategoryById(id);
        oldCategory.setName(categoryRequest.name());
        categoryRepository.save(oldCategory);
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = getCategoryById(id);
        categoryRepository.delete(category);
    }
}
