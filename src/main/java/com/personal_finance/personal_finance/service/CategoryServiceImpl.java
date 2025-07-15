package com.personal_finance.personal_finance.service;


import com.personal_finance.personal_finance.dto.request.CategoryRequest;
import com.personal_finance.personal_finance.dto.CategoryResponse;
import com.personal_finance.personal_finance.entity.Category;
<<<<<<< HEAD
import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.exception.ResourceNotFoundException;
import com.personal_finance.personal_finance.exception.transaction.DuplicateResourceException;
import com.personal_finance.personal_finance.exception.transaction.ForbiddenActionException;
=======
import com.personal_finance.personal_finance.exception.ResourceNotFoundException;
>>>>>>> 3b63623 (chore: use existing resource not found exception)
import com.personal_finance.personal_finance.mapper.CategoryMapper;
import com.personal_finance.personal_finance.repository.CategoryRepository;
<<<<<<< HEAD
import com.personal_finance.personal_finance.security.UserAuthHelperService;
import lombok.RequiredArgsConstructor;
=======
import org.springframework.security.access.prepost.PreAuthorize;
>>>>>>> f6ef8bb (feat(auth): add authorization for categories retrieval)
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
        User currentUser = authService.getCurrentUser();
        List<Category> systemCategories = categoryRepository.findByUserIsNull();
        List<Category> combinedCategories = new ArrayList<>(systemCategories);

        List<Category> userCategories = categoryRepository.findByUser(currentUser);
        combinedCategories.addAll(userCategories);

        return combinedCategories.stream()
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
        String capitalizedCategoryName = capitalizeCategoryName(categoryRequest.name());
        User user = authService.getCurrentUser();
        categoryExists(capitalizedCategoryName, user);

        Category category = Category.builder()
                .name(categoryRequest.name())
                .user(user)
                .isCustom(true)
                .build();
        categoryRepository.save(category);
    }

    @Override
    public void updateCategory(Long id, CategoryRequest categoryRequest) {
        User currentUser = authService.getCurrentUser();
        Category oldCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));

        if (oldCategory.getUser() == null || !oldCategory.getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenActionException("You are not authorized to update this category.");
        }
        oldCategory.setName(categoryRequest.name());
        categoryRepository.save(oldCategory);
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));

        User currentUser = authService.getCurrentUser();

        if (category.getUser() == null || !category.getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenActionException("You are not authorized to delete this category.");
        }

        categoryRepository.delete(category);
    }

    private void categoryExists(String capitalizedCategoryName, User user) {

        if (categoryRepository.findByNameAndUser(capitalizedCategoryName, user).isPresent()){
            throw new DuplicateResourceException("Category '" + capitalizedCategoryName + "' already exists for the current user.");
        }

        if (categoryRepository.findByName(capitalizedCategoryName).isPresent() &&
                categoryRepository.findByName(capitalizedCategoryName).get().getUser() == null) {
            throw new DuplicateResourceException("A system-defined category with the name '" + capitalizedCategoryName + "' already exists.");
        }

    }

    private String capitalizeCategoryName(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        return Character.toUpperCase(name.charAt(0)) + name.substring(1).toLowerCase();
    }
}
