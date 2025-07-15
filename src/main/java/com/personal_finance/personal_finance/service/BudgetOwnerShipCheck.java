package com.personal_finance.personal_finance.service;


import com.personal_finance.personal_finance.repository.BudgetRepository;
import org.springframework.stereotype.Component;

@Component("budgetOwnershipService")
public class BudgetOwnerShipCheck {

    private final BudgetRepository budgetRepository;

    public BudgetOwnerShipCheck(BudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
    }

    public boolean checkBudgetOwnership(Long ownerId) {
        return budgetRepository.existsByUserId(ownerId);
    }

    public boolean checkBudgetOwnership(Long id, Long ownerId) {
        return budgetRepository.existsByIdAndUserId(id, ownerId);
    }
}
