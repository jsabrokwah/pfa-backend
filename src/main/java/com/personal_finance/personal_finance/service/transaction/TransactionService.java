package com.personal_finance.personal_finance.service.transaction;

import com.personal_finance.personal_finance.dto.transaction.request.ProjectedBillFilterRequest;
import com.personal_finance.personal_finance.dto.transaction.request.TransactionCreationRequest;
import com.personal_finance.personal_finance.dto.transaction.request.TransactionUpdateRequest;
import com.personal_finance.personal_finance.dto.transaction.response.CustomApiResponse;
import com.personal_finance.personal_finance.dto.transaction.response.ProjectedBillsResponseDto;
import com.personal_finance.personal_finance.dto.transaction.response.TransactionDataResponse;
import com.personal_finance.personal_finance.dto.transaction.response.TransactionResponse;
import com.personal_finance.personal_finance.entity.transaction.Transaction;
import com.personal_finance.personal_finance.enums.transaction.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TransactionService {
    CustomApiResponse<TransactionResponse> createTransaction(TransactionCreationRequest requestBody);
    Page<TransactionResponse> getTransactions(
            TransactionType transactionType,
            List<Long> categoryIds,
            String searchKeyword,
            Pageable pageable
    );
    TransactionResponse getUserTransactionById(Long transactionId);

    CustomApiResponse<TransactionResponse> updateTransaction(Long transactionId, TransactionUpdateRequest updateRequest);

    void deleteTransaction(Long transactionId);

    TransactionDataResponse getTransactionData();

    ProjectedBillsResponseDto getProjectedRecurringBills(ProjectedBillFilterRequest filterRequest, Pageable pageable);
}
