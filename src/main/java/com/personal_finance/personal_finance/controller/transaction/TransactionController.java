package com.personal_finance.personal_finance.controller.transaction;

import com.personal_finance.personal_finance.dto.transaction.request.TransactionCreationRequest;
import com.personal_finance.personal_finance.dto.transaction.response.CustomApiResponse;
import com.personal_finance.personal_finance.dto.transaction.response.TransactionResponse;
import com.personal_finance.personal_finance.service.transaction.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
}
