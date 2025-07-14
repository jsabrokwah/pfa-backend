package com.personal_finance.personal_finance.mapper.transaction;

import com.personal_finance.personal_finance.dto.transaction.response.CategoryResponse;
import com.personal_finance.personal_finance.entity.transaction.Category;

public class CategoryMapper {
    public static CategoryResponse toResponse(Category category) {
        if (category == null) {
            return null;
        }
        return new CategoryResponse(
                category.getId(),
                category.getName()
        );
    }
}