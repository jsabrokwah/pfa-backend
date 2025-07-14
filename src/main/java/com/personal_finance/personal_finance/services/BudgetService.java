package com.personal_finance.personal_finance.services;

import com.personal_finance.personal_finance.dto.BudgetRequest;
import com.personal_finance.personal_finance.dto.BudgetResponse;
import com.personal_finance.personal_finance.entities.Budget;

import java.util.List;

public interface BudgetService {
    void createBudget(BudgetRequest budget);
    void updateBudget(Long id, BudgetRequest budget);
    void deleteBudget(Long id);
    List<BudgetResponse> getAllBudgets();
}
