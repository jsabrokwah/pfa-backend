package com.personal_finance.personal_finance.repository.transaction.specification;

import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.entity.transaction.Transaction;
import com.personal_finance.personal_finance.enums.transaction.TransactionType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class TransactionSpecification {

    /**
     * Creates a Specification to filter transactions by the owning user.
     * @param user The User entity whose transactions are to be retrieved.
     * @return A Specification for filtering by user.
     */
    public static Specification<Transaction> byUser(User user) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("user"), user);
    }

    /**
     * Creates a Specification to filter transactions by type (INCOME or EXPENSE).
     * @param type The TransactionType to filter by.
     * @return A Specification for filtering by transaction type.
     */
    public static Specification<Transaction> byTransactionType(TransactionType type) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("type"), type);
    }

    /**
     * Creates a Specification to filter transactions by a list of category IDs.
     * @param categoryIds A list of category IDs to filter by.
     * @return A Specification for filtering by categories.
     */
    public static Specification<Transaction> byCategoryIds(List<Long> categoryIds) {
        return (root, query, criteriaBuilder) ->
                root.get("category").get("id").in(categoryIds);
    }

    /**
     * Creates a Specification to search for transactions by recipient/sender name.
     * The search is case-insensitive and checks for partial matches.
     * @param keyword The search keyword.
     * @return A Specification for searching by recipient/sender.
     */
    public static Specification<Transaction> byRecipientSenderContains(String keyword) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(criteriaBuilder.lower(root.get("recipientSender")), "%" + keyword.toLowerCase() + "%");
    }

    /**
     * Combines multiple specifications with an AND conjunction.
     * This method is crucial for applying all filters simultaneously.
     *
     * @param user The user whose transactions are being retrieved.
     * @param transactionType Optional transaction type to filter by.
     * @param categoryIds Optional list of category IDs to filter by.
     * @param searchKeyword Optional keyword to search in recipient/sender.
     * @return A combined Specification.
     */
    public static Specification<Transaction> filterTransactions(
            User user,
            TransactionType transactionType,
            List<Long> categoryIds,
            String searchKeyword) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(criteriaBuilder.equal(root.get("user"), user));

            if (transactionType != null) {
                predicates.add(criteriaBuilder.equal(root.get("type"), transactionType));
            }

            if (categoryIds != null && !categoryIds.isEmpty()) {
                predicates.add(root.get("category").get("id").in(categoryIds));
            }

            if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
                String lowerCaseKeyword = "%" + searchKeyword.toLowerCase() + "%";
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("recipientSender")), lowerCaseKeyword));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}