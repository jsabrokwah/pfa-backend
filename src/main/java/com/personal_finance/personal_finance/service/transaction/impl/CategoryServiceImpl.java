package com.personal_finance.personal_finance.service.transaction.impl;

import com.personal_finance.personal_finance.dto.transaction.request.CategoryRequest;
import com.personal_finance.personal_finance.dto.transaction.response.CategoryResponse;
import com.personal_finance.personal_finance.dto.transaction.response.CustomApiResponse;
import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.entity.transaction.Category;
import com.personal_finance.personal_finance.exception.transaction.DuplicateResourceException;
import com.personal_finance.personal_finance.mapper.transaction.CategoryMapper;
import com.personal_finance.personal_finance.repository.UserRepository;
import com.personal_finance.personal_finance.repository.transaction.CategoryRepository;
import com.personal_finance.personal_finance.security.AuthService;
import com.personal_finance.personal_finance.service.transaction.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final AuthService authService;

    @Override
    public CustomApiResponse<CategoryResponse> createCategory(CategoryRequest requestBody) {
        String capitalizedCategoryName = capitalizeCategoryName(requestBody.name());
        User user = authService.getCurrentUser();
        categoryExists(capitalizedCategoryName, user);

        Category category = Category.builder()
                .name(capitalizedCategoryName)
                .user(user)
                .isCustom(true)
                .build();
        Category savedCategory = categoryRepository.save(category);
        CategoryResponse response = CategoryMapper.toResponse(savedCategory);
        return CustomApiResponse.success(response);
    }

    @Override
    public CustomApiResponse<List<CategoryResponse>> getAllCategories() {
        User currentUser = authService.getCurrentUser();
        List<Category> systemCategories = categoryRepository.findByUserIsNull();
        List<Category> combinedCategories = new ArrayList<>(systemCategories);

        List<Category> userCategories = categoryRepository.findByUser(currentUser);
        combinedCategories.addAll(userCategories);


        List<CategoryResponse> categoryResponseList = combinedCategories.stream()
                .map(CategoryMapper::toResponse)
                .collect(Collectors.toList());

        return new CustomApiResponse<>(
                true,
                "Categories retrieved successfully",
                categoryResponseList,
                LocalDateTime.now()
        );

    }

    private String capitalizeCategoryName(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        return name.substring(0, 1).toUpperCase() + name.substring(1);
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
}
