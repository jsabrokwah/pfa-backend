package com.personal_finance.personal_finance.service.transaction.impl;

import com.personal_finance.personal_finance.dto.transaction.request.TransactionCreationRequest;
import com.personal_finance.personal_finance.dto.transaction.response.CustomApiResponse;
import com.personal_finance.personal_finance.dto.transaction.response.TransactionResponse;
import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.entity.transaction.Category;
import com.personal_finance.personal_finance.entity.transaction.Transaction;
import com.personal_finance.personal_finance.exception.ResourceNotFoundException;
import com.personal_finance.personal_finance.mapper.transaction.TransactionMapper;
import com.personal_finance.personal_finance.repository.transaction.CategoryRepository;
import com.personal_finance.personal_finance.repository.transaction.TransactionRepository;
import com.personal_finance.personal_finance.security.UserAuthHelperService;
import com.personal_finance.personal_finance.service.transaction.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class TransactionServiceImpl implements TransactionService {

    private final UserAuthHelperService authService;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;

    @Override
    public CustomApiResponse<TransactionResponse> createTransaction(TransactionCreationRequest requestBody) {
        User user = authService.getCurrentUser();

        Category category = categoryRepository.findById(requestBody.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + requestBody.categoryId()));

        Transaction transaction = Transaction.builder()
                .user(user)
                .recipientSender(requestBody.recipientSender())
                .amount(requestBody.amount())
                .type(requestBody.transactionType())
                .category(category)
                .transactionDate(requestBody.transactionDate())
                .isRecurring(requestBody.isRecurring())
                .frequency(requestBody.isRecurring() ? requestBody.frequency() : null)
                .endDate(requestBody.isRecurring() ? requestBody.endDate() : null)
                .transactionImage(requestBody.transactionImage())
                .build();

        Transaction createdTransaction = transactionRepository.save(transaction);
        TransactionResponse response = TransactionMapper.toResponse(createdTransaction);
        return CustomApiResponse.success(response);
    }
}
