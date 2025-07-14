package com.personal_finance.personal_finance.mappers;


import com.personal_finance.personal_finance.dto.CategoryResponse;
import com.personal_finance.personal_finance.entities.Category;

public class CategoryMapper {

    public static CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName()
        );
    }
}
