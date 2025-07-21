package com.personal_finance.personal_finance.mapper.transaction;

import com.personal_finance.personal_finance.dto.transaction.response.TransactionResponse;
import com.personal_finance.personal_finance.dto.transaction.response.TransactionSummaryResponse;
import com.personal_finance.personal_finance.entity.transaction.Transaction;

public class TransactionMapper {
    public static TransactionResponse toResponse(Transaction transaction) {
        if (transaction == null) {
            return null;
        }
        return new TransactionResponse(
                transaction.getId(),
                transaction.getUser().getId(),
                transaction.getRecipientSender(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getCategory().getName(),
                transaction.getTransactionDate(),
                transaction.isRecurring(),
                transaction.getFrequency(),
                transaction.getEndDate(),
                transaction.getTransactionImage(),
                transaction.getCategory().getId(),
                transaction.getCreatedAt()
        );
    }

    public static TransactionSummaryResponse toSummaryResponse(Transaction transaction) {
        if (transaction == null) {
            return null;
        }
        return new TransactionSummaryResponse(
                transaction.getId(),
                transaction.getTransactionImage(),
                transaction.getRecipientSender(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getTransactionDate()
        );
    }
}
