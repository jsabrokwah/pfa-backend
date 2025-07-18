package com.personal_finance.personal_finance.controller;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.personal_finance.personal_finance.dto.ApiResponse;
import com.personal_finance.personal_finance.dto.BudgetColorSummary;
import com.personal_finance.personal_finance.dto.BudgetOverview;
import com.personal_finance.personal_finance.dto.request.BudgetRequest;
import com.personal_finance.personal_finance.dto.BudgetResponse;
import com.personal_finance.personal_finance.security.AuthUser;
import com.personal_finance.personal_finance.service.BudgetService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/budgets")
@Tag(name = "Budget Management", description = "Operations related to budget creation and manipulation.")
public class BudgetController {

    public final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BudgetResponse>>>  getBudgets() {
        List<BudgetResponse> budgets = budgetService.getAllBudgets();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(
                true,
                "Budget retrieval successful",
                budgets
        ));
    }
    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<List<BudgetOverview>>> getBudgetOverview() throws JsonProcessingException {
        AuthUser authUser = (AuthUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        List<BudgetOverview> data = budgetService.getBudgetSummaries(authUser.getId());
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(
                true,
                "success",
                data
        ));
    }

    @GetMapping("/chart")
    public ResponseEntity<ApiResponse<BudgetColorSummary>>  getBudgetChart() throws JsonProcessingException {
        AuthUser authUser = (AuthUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        BudgetColorSummary budgetColorSummary = budgetService.getBudgetColorSummary(authUser.getId());
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(
                true,
                "Success",
                budgetColorSummary
        ));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BudgetResponse>> createBudget(@RequestBody BudgetRequest budgetRequest) {
        BudgetResponse budgetResponse = budgetService.createBudget(budgetRequest);
       return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(
               true,
               "Budget created successfully",
               budgetResponse
       ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BudgetResponse>> updateBudget(@PathVariable Long id, @Valid @RequestBody BudgetRequest budgetRequest) {
        BudgetResponse budgetResponse = budgetService.updateBudget(id, budgetRequest);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(
                true,
                "Budget updated successfully",
                budgetResponse
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBudget(@PathVariable Long id) {
        budgetService.deleteBudget(id);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "Budget deleted successfully"));
    }
}
