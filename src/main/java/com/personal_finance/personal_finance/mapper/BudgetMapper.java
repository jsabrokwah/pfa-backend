package com.personal_finance.personal_finance.mapper;

import com.personal_finance.personal_finance.dto.BudgetResponse;
import com.personal_finance.personal_finance.dto.CategoryResponse;
import com.personal_finance.personal_finance.dto.ColorTagResponse;
import com.personal_finance.personal_finance.entity.Budget;
import com.personal_finance.personal_finance.entity.Category;
import com.personal_finance.personal_finance.entity.ColorTag;

public class BudgetMapper {

    public static BudgetResponse toResponse(Budget budget) {
        return new BudgetResponse(
                budget.getId(),
                toCategoryResponse(budget.getCategory()),
                budget.getTotalSpent(),
                budget.getMaxSpending(),
                toColorTagResponse(budget.getColorTag()),
                budget.getCreatedAt()
        );
    }

    private static CategoryResponse toCategoryResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName());
    }

    private static ColorTagResponse toColorTagResponse(ColorTag tag) {
        return new ColorTagResponse(tag.getId(), tag.getHexCode(), tag.getLabel());
    }
}
