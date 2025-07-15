package com.personal_finance.personal_finance.service;


import com.personal_finance.personal_finance.dto.request.BudgetRequest;
import com.personal_finance.personal_finance.dto.BudgetResponse;
import com.personal_finance.personal_finance.entity.Budget;
import com.personal_finance.personal_finance.entity.Category;
import com.personal_finance.personal_finance.entity.ColorTag;
import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.exception.ResourceNotFoundException;
import com.personal_finance.personal_finance.mapper.BudgetMapper;
import com.personal_finance.personal_finance.repository.BudgetRepository;
import com.personal_finance.personal_finance.security.AuthUser;
import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryService categoryService;
    private final ColorTagService colorTagService;
    private final UserService userService;

    private final Logger logger = Logger.getLogger(BudgetServiceImpl.class.getName());

    public BudgetServiceImpl(BudgetRepository budgetRepository, CategoryService categoryService, ColorTagService colorTagService, UserService userService) {
        this.budgetRepository = budgetRepository;
        this.categoryService = categoryService;
        this.colorTagService = colorTagService;
        this.userService = userService;
    }

    public Budget getBudgetById(Long id) {
        return budgetRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Budget not found"));
    }

    @Override
    @PreAuthorize("isAuthenticated()")
    public void createBudget(BudgetRequest budgetRequest) {
        AuthUser authUser = (AuthUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userService.getUser(authUser.getId());
        ColorTag colorTag = colorTagService.getColorTagById(budgetRequest.colorTagId());
        Category category = categoryService.getCategoryById(budgetRequest.categoryId());
        Budget budgetEntity = Budget.builder()
                .category(category)
                .maxSpending(budgetRequest.maxSpending())
                .colorTag(colorTag)
                .user(user)
                .build();
        budgetRepository.save(budgetEntity);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('USER') and @budgetOwnershipService.checkBudgetOwnership(#id,authentication.principal.id)")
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
    @PreAuthorize("hasAuthority('USER') and @budgetOwnershipService.checkBudgetOwnership(#id,authentication.principal.id)")
    public void deleteBudget(Long id) {
        Budget budgetToRemove = getBudgetById(id);
        budgetRepository.delete(budgetToRemove);
    }


    @Override
    @PreAuthorize("hasAuthority('USER') and @budgetOwnershipService.checkBudgetOwnership(authentication.principal.id)")
    public List<BudgetResponse> getAllBudgets() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        logger.info("Principal: " + auth.getPrincipal());
        logger.info("Authorities: " + auth.getAuthorities());
        AuthUser authUser = (AuthUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return budgetRepository.findAllByUserId(authUser.getId()).stream()
                .map(BudgetMapper::toResponse)
                .collect(Collectors.toList());
    }

}
