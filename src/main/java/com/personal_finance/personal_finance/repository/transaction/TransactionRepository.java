package com.personal_finance.personal_finance.repository.transaction;

import com.personal_finance.personal_finance.entity.Category;
import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.entity.transaction.Transaction;
import com.personal_finance.personal_finance.enums.transaction.TransactionType;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {
    Optional<Transaction> findByIdAndUser(Long transactionId, User currentUser);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.user = :user AND t.type = :type")
    BigDecimal sumAmountByUserAndType(User user, TransactionType type);

    List<Transaction> findByUserAndIsRecurringTrue(User currentUser);

    List<Transaction> findByUserAndTransactionDateBetweenAndIsRecurringFalse(User currentUser, LocalDate paidStartDate, LocalDate paidEndDate);

    List<Transaction> findByUserOrderByTransactionDateDesc(User currentUser, PageRequest pageRequest);

    List<Transaction> findByUserAndIsRecurringTrueOrderByCreatedAtDesc(User currentUser, PageRequest pageRequest);

    List<Transaction> findByUserAndTransactionDateBetween( User currentUser, LocalDate paidPeriodStartDate, LocalDate paidPeriodEndDate);

    @Query("""
    SELECT COUNT(t) > 0 FROM Transaction t
    WHERE t.user = :user
      AND t.recipientSender = :recipientSender
      AND t.amount = :amount
      AND t.category = :category
      AND t.type = :type
      AND t.createdAt BETWEEN :startTime AND :endTime
""")
    boolean existsDuplicateTransactionInTimeWindow(
            @Param("user") User user,
            @Param("recipientSender") String recipientSender,
            @Param("amount") BigDecimal amount,
            @Param("category") Category category,
            @Param("type") TransactionType type,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
}
