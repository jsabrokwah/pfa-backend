package com.personal_finance.personal_finance.service.transaction;

import com.personal_finance.personal_finance.dto.transaction.request.TransactionCreationRequest;
import com.personal_finance.personal_finance.dto.transaction.response.CustomApiResponse;
import com.personal_finance.personal_finance.dto.transaction.response.TransactionResponse;

public interface TransactionService {
    CustomApiResponse<TransactionResponse> createTransaction(TransactionCreationRequest requestBody);
}
