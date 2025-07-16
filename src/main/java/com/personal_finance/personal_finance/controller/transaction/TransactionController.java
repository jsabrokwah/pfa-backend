package com.personal_finance.personal_finance.controller.transaction;

import com.personal_finance.personal_finance.dto.ApiResponse;
import com.personal_finance.personal_finance.dto.transaction.request.ProjectedBillFilterRequest;
import com.personal_finance.personal_finance.dto.transaction.request.TransactionCreationRequest;
import com.personal_finance.personal_finance.dto.transaction.request.TransactionUpdateRequest;
import com.personal_finance.personal_finance.dto.transaction.response.CustomApiResponse;
import com.personal_finance.personal_finance.dto.transaction.response.ProjectedBillsResponseDto;
import com.personal_finance.personal_finance.dto.transaction.response.TransactionDataResponse;
import com.personal_finance.personal_finance.dto.transaction.response.TransactionResponse;
import com.personal_finance.personal_finance.enums.transaction.TransactionType;
import com.personal_finance.personal_finance.service.transaction.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/transactions")
@Tag(name = "Transaction Management", description = "Operations related to creating, viewing, updating, and deleting user financial transactions.")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping(consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @Operation(summary = "Create a new transaction with optional image upload (multipart/form-data)",
            description = "Use this for transactions with file attachments. Fields are sent as form-data.")
    public ResponseEntity<CustomApiResponse<TransactionResponse>> createTransactionWithFile(@Valid @ModelAttribute TransactionCreationRequest requestBody
                                                                                    ){
        CustomApiResponse<TransactionResponse> response = transactionService.createTransaction(requestBody);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE})
    @Operation(summary = "Create a new transaction (JSON)",
            description = "Use this for transactions without image uploads. Fields are sent as JSON in the body.")
    public ResponseEntity<CustomApiResponse<TransactionResponse>> createTransactionJson(@Valid @RequestBody TransactionCreationRequest requestBody
    ){
        CustomApiResponse<TransactionResponse> response = transactionService.createTransaction(requestBody);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get all transactions for the authenticated user",
            description = "Retrieves a paginated and filterable list of transactions.")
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


    @Operation(summary = "Get a transaction by its ID",
            description = "Retrieves details of a specific transaction by its unique identifier for the authenticated user.")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransactionById(
            @PathVariable Long id) {
        TransactionResponse response = transactionService.getUserTransactionById(id);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "Transaction details", response));
    }

    @PatchMapping(value = "/{id}", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @Operation(summary = "Update an already existing transaction with optional image upload (multipart/form-data)",
            description = "Use this for transactions with file attachments. Fields are sent as form-data.")
    public ResponseEntity<CustomApiResponse<TransactionResponse>> updateTransactionWithFile(
            @Parameter(description = "ID of the transaction to update", example = "1")
            @PathVariable Long id,
            @Valid @ModelAttribute TransactionUpdateRequest updateRequest
    ) {
        CustomApiResponse<TransactionResponse> response = transactionService.updateTransaction(id, updateRequest);
        return ResponseEntity.ok(response);
    }

    @PatchMapping(value = "/{id}", consumes = {MediaType.APPLICATION_JSON_VALUE})
    @Operation(summary = "Update an already existing transaction (JSON)",
            description = "Use this for transactions without image uploads. Fields are sent as JSON in the body.")
    public ResponseEntity<CustomApiResponse<TransactionResponse>> updateTransactionJson(
            @Parameter(description = "ID of the transaction to update", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody TransactionUpdateRequest updateRequest
    ) {
        CustomApiResponse<TransactionResponse> response = transactionService.updateTransaction(id, updateRequest);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Delete a transaction",
            description = "Deletes a transaction by its ID for the authenticated user.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(new ApiResponse<>(true, "Transaction deleted successfully", null));
    }

    @Operation(summary = "Get aggregated transaction data",
            description = "Retrieves a summary of transaction data.")
    @GetMapping("/data")
    public ResponseEntity<ApiResponse<TransactionDataResponse>> getTransactionData() {
        TransactionDataResponse transactionData = transactionService.getTransactionData();
        return ResponseEntity.ok(new ApiResponse<>(true, "Transaction data retrieved successfully", transactionData));
    }

    @GetMapping("/projected-bills")
    @Operation(summary = "Get projected recurring bill instances and summary for the authenticated user",
            description = "Retrieves a paginated list of future recurring bill instances based on recorded recurring transactions. " +
                    "Allows filtering by search keyword, amount range, and projection date range, and optional paid period for summary.")

    public ResponseEntity<ProjectedBillsResponseDto> getProjectedRecurringBills(
            @Valid @ModelAttribute ProjectedBillFilterRequest filterRequest,
            @Parameter(description = "Pagination and sorting information for the projected bills list. " +
                    "Format: page=<number>&size=<number>&sort=<field>,<direction>.")
            Pageable pageable
    ) {
        ProjectedBillsResponseDto response = transactionService.getProjectedRecurringBills(filterRequest, pageable);
        return ResponseEntity.ok(response);
    }
}
