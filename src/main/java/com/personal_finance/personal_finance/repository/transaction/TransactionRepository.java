package com.personal_finance.personal_finance.repository.transaction;

import com.personal_finance.personal_finance.entity.transaction.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
}
