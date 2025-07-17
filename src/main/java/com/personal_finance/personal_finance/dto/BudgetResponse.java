package com.personal_finance.personal_finance.dto;


import java.time.LocalDate;

public record BudgetResponse(
        Long id,
        CategoryResponse category,
        Double totalSpent,
        Double maxSpending,
        ColorTagResponse colorTag,
        LocalDate createdAt
) {}