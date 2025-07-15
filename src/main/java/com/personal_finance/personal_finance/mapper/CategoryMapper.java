package com.personal_finance.personal_finance.mapper;


import com.personal_finance.personal_finance.dto.CategoryResponse;
import com.personal_finance.personal_finance.entity.Category;

public class CategoryMapper {

    public static CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName()
        );
    }
}
