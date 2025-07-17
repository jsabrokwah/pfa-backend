package com.personal_finance.personal_finance.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.personal_finance.personal_finance.dto.BudgetColorSummary;
import com.personal_finance.personal_finance.dto.BudgetOverview;
import com.personal_finance.personal_finance.dto.request.BudgetRequest;
import com.personal_finance.personal_finance.dto.BudgetResponse;

import java.util.List;

public interface BudgetService {
    void createBudget(BudgetRequest budget);
    void updateBudget(Long id, BudgetRequest budget);
    void deleteBudget(Long id);
    List<BudgetResponse> getAllBudgets();
    List<BudgetOverview> getBudgetSummaries(Long userId) throws JsonProcessingException;
    BudgetColorSummary getBudgetColorSummary(Long userId);
}
