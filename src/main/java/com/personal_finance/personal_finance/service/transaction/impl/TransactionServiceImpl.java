package com.personal_finance.personal_finance.service.transaction.impl;

import com.personal_finance.personal_finance.dto.transaction.request.TransactionCreationRequest;
import com.personal_finance.personal_finance.dto.transaction.response.CustomApiResponse;
import com.personal_finance.personal_finance.dto.transaction.response.TransactionResponse;
import com.personal_finance.personal_finance.service.transaction.TransactionService;
import org.springframework.stereotype.Service;

@Service
public class TransactionServiceImpl implements TransactionService {
    @Override
    public CustomApiResponse<TransactionResponse> createTransaction(TransactionCreationRequest requestBody) {
        return null;
    }
}
