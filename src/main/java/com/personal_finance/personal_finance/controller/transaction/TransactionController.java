package com.personal_finance.personal_finance.controller.transaction;

import com.personal_finance.personal_finance.dto.ApiResponse;
import com.personal_finance.personal_finance.dto.transaction.request.TransactionCreationRequest;
import com.personal_finance.personal_finance.dto.transaction.request.TransactionUpdateRequest;
import com.personal_finance.personal_finance.dto.transaction.response.CustomApiResponse;
import com.personal_finance.personal_finance.dto.transaction.response.TransactionDataResponse;
import com.personal_finance.personal_finance.dto.transaction.response.TransactionResponse;
import com.personal_finance.personal_finance.enums.transaction.TransactionType;
import com.personal_finance.personal_finance.service.transaction.TransactionService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<CustomApiResponse<TransactionResponse>> createTransaction(@Valid @ModelAttribute TransactionCreationRequest requestBody
                                                                                    ){
        CustomApiResponse<TransactionResponse> response = transactionService.createTransaction(requestBody);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getTransactions(
            @Parameter(description = "Filter by transaction type (INCOME, EXPENSE). Leave empty for all types.", example = "EXPENSE")
            @RequestParam(required = false) TransactionType transactionType,

            @Parameter(description = "Filter by one or more category IDs. Provide as comma-separated values (e.g., 1,2,3).", example = "1,5")
            @RequestParam(required = false) List<Long> categoryIds,

            @Parameter(description = "Search keyword for recipient/sender name (case-insensitive partial match).", example = "Starbucks")
            @RequestParam(required = false) String searchKeyword,

            @Parameter(description = "Pagination and sorting information. " +
                    "Format: page=<number>&size=<number>&sort=<field>,<direction>. " +
                    "Sort fields: 'transactionDate', 'amount', 'recipientSender'. " +
                    "Directions: 'asc' or 'desc'.")
            Pageable pageable
    ) {
        Page<TransactionResponse> transactions = transactionService.getTransactions(
                transactionType,
                categoryIds,
                searchKeyword,
                pageable
        );

        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "Transactions list", transactions));

    }


    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransactionById(
            @PathVariable Long id) {
        TransactionResponse response = transactionService.getUserTransactionById(id);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "Transaction details", response));
    }

    @PatchMapping(value = "/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<CustomApiResponse<TransactionResponse>> updateTransaction(
            @Parameter(description = "ID of the transaction to update", example = "1")
            @PathVariable Long id,
            @Valid @ModelAttribute TransactionUpdateRequest updateRequest
    ) {
        CustomApiResponse<TransactionResponse> response = transactionService.updateTransaction(id, updateRequest);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(new ApiResponse<>(true, "Transaction deleted successfully", null));
    }

    @GetMapping("/data")
    public ResponseEntity<ApiResponse<TransactionDataResponse>> getTransactionData() {
        TransactionDataResponse transactionData = transactionService.getTransactionData();
        return ResponseEntity.ok(new ApiResponse<>(true, "Transaction data retrieved successfully", transactionData));
    }
}
