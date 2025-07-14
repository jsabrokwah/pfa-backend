package com.personal_finance.personal_finance.services.impl;


import com.personal_finance.personal_finance.dto.BudgetRequest;
import com.personal_finance.personal_finance.dto.BudgetResponse;
import com.personal_finance.personal_finance.entities.Budget;
import com.personal_finance.personal_finance.entities.Category;
import com.personal_finance.personal_finance.entities.ColorTag;
import com.personal_finance.personal_finance.exceptions.ResourceNotFound;
import com.personal_finance.personal_finance.mappers.BudgetMapper;
import com.personal_finance.personal_finance.repositories.BudgetRepository;
import com.personal_finance.personal_finance.services.BudgetService;
import com.personal_finance.personal_finance.services.CategoryService;
import com.personal_finance.personal_finance.services.ColorTagService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryService categoryService;
    private final ColorTagService colorTagService;

    public BudgetServiceImpl(BudgetRepository budgetRepository, CategoryService categoryService, ColorTagService colorTagService) {
        this.budgetRepository = budgetRepository;
        this.categoryService = categoryService;
        this.colorTagService = colorTagService;
    }

    public Budget getBudgetById(Long id) {
        return budgetRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFound("Budget not found"));
    }

    @Override
    public void createBudget(BudgetRequest budgetRequest) {
        ColorTag colorTag = colorTagService.getColorTagById(budgetRequest.colorTagId());
        Category category = categoryService.getCategoryById(budgetRequest.categoryId());
        Budget budgetEntity = Budget.builder()
                .category(category)
                .maxSpending(budgetRequest.maxSpending())
                .colorTag(colorTag)
                .build();
        budgetRepository.save(budgetEntity);
    }

    @Override
    @Transactional
    public void updateBudget(Long id, BudgetRequest budgetRequest) {
        ColorTag colorTag = colorTagService.getColorTagById(budgetRequest.colorTagId());
        Category category = categoryService.getCategoryById(budgetRequest.categoryId());
        Budget oldBudget = getBudgetById(id);
        oldBudget.setCategory(category);
        oldBudget.setColorTag(colorTag);
        oldBudget.setMaxSpending(budgetRequest.maxSpending());

        budgetRepository.save(oldBudget);
    }

    @Override
    @Transactional
    public void deleteBudget(Long id) {
        Budget budgetToRemove = getBudgetById(id);
        budgetRepository.delete(budgetToRemove);
    }


    @Override
    public List<BudgetResponse> getAllBudgets() {
        return budgetRepository.findAll().stream()
                .map(BudgetMapper::toResponse)
                .collect(Collectors.toList());
    }
}
