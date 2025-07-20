package com.personal_finance.personal_finance.service;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.personal_finance.personal_finance.dto.BudgetColorSummary;
import com.personal_finance.personal_finance.dto.BudgetOverview;
import com.personal_finance.personal_finance.dto.request.BudgetRequest;
import com.personal_finance.personal_finance.dto.BudgetResponse;
import com.personal_finance.personal_finance.entity.Budget;
import com.personal_finance.personal_finance.entity.Category;
import com.personal_finance.personal_finance.entity.ColorTag;
import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.exception.BudgetEditCheckException;
import com.personal_finance.personal_finance.exception.PotEditCheckException;
import com.personal_finance.personal_finance.exception.ResourceExistsException;
import com.personal_finance.personal_finance.exception.ResourceNotFoundException;
import com.personal_finance.personal_finance.mapper.BudgetMapper;
import com.personal_finance.personal_finance.repository.BudgetRepository;
import com.personal_finance.personal_finance.security.AuthUser;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryService categoryService;
    private final ColorTagService colorTagService;
    private final UserService userService;

    @PersistenceContext
    private EntityManager entityManager;

    private final ObjectMapper objectMapper;


    public BudgetServiceImpl(BudgetRepository budgetRepository, CategoryService categoryService, ColorTagService colorTagService, UserService userService, EntityManager entityManager, ObjectMapper objectMapper) {
        this.budgetRepository = budgetRepository;
        this.categoryService = categoryService;
        this.colorTagService = colorTagService;
        this.userService = userService;
        this.entityManager = entityManager;
        this.objectMapper = objectMapper;
    }


    public Budget getBudgetById(Long id) {
        return budgetRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Budget not found"));
    }

    public void checkExistingCategory(Long userId, Long categoryId) {
        boolean exists = budgetRepository.existsByUserIdAndCategoryId(userId, categoryId);
        if (exists) {
            throw new ResourceExistsException("A budget exists for this category");
        }
    }

    @Override
    @PreAuthorize("isAuthenticated()")
    public BudgetResponse createBudget(BudgetRequest budgetRequest) {
        AuthUser authUser = (AuthUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userService.getUser(authUser.getId());
        checkExistingCategory(authUser.getId(),budgetRequest.categoryId());
        ColorTag colorTag = colorTagService.getColorTagById(budgetRequest.colorTagId());
        Category category = categoryService.getCategoryById(budgetRequest.categoryId());
        Budget budgetEntity = Budget.builder()
                .category(category)
                .maxSpending(budgetRequest.maxSpending())
                .colorTag(colorTag)
                .user(user)
                .build();
        return BudgetMapper.toResponse(
                budgetRepository.save(budgetEntity)
        );
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('USER') and @budgetOwnershipService.checkBudgetOwnership(#id,authentication.principal.id)")
    public BudgetResponse updateBudget(Long id, BudgetRequest budgetRequest) {
        ColorTag colorTag = colorTagService.getColorTagById(budgetRequest.colorTagId());
        Category category = categoryService.getCategoryById(budgetRequest.categoryId());
        Budget oldBudget = getBudgetById(id);
        checkBudgetEditMaxSpendingMustNotBeLessThanCurrentSpent(
                oldBudget.getTotalSpent(),
                budgetRequest.maxSpending()
        );
        oldBudget.setCategory(category);
        oldBudget.setColorTag(colorTag);
        oldBudget.setMaxSpending(budgetRequest.maxSpending());

        return BudgetMapper.toResponse(
                budgetRepository.save(oldBudget)
        );
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('USER') and @budgetOwnershipService.checkBudgetOwnership(#id,authentication.principal.id)")
    public void deleteBudget(Long id) {
        Budget budgetToRemove = getBudgetById(id);
        budgetRepository.delete(budgetToRemove);
    }


    @Override
    @PreAuthorize("hasAuthority('USER')")
    public List<BudgetResponse> getAllBudgets() {
        AuthUser authUser = (AuthUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return budgetRepository.findAllByUserId(authUser.getId()).stream()
                .map(BudgetMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<BudgetOverview> getBudgetSummaries(Long userId) {
        String sql = buildBudgetSummariesSql();
        List<Object[]> rows = executeNativeQuery(sql, userId);
        return mapRowsToBudgetOverviews(rows);
    }

    private String buildBudgetSummariesSql() {
        return """
SELECT
    b.id AS budget_id,
    b.max_spending,
    b.created_at AS budget_created_at,

    json_build_object(
        'id', cat.id,
        'name', cat.name
    ) AS category,

    json_build_object(
        'id', ct.id,
        'hex_code', ct.hex_code,
        'label', ct.label
    ) AS color_tag,

    COALESCE(category_totals.total_spent, 0) AS total_spent,

    COALESCE(
        (
            SELECT JSON_AGG(transaction_data)
            FROM (
                SELECT
                    t.id AS "transactionId",  -- CamelCase alias
                    t.amount,
                    t.recipient_sender AS "recipientSender",  -- CamelCase alias
                    t.transaction_image AS "transactionImage",  -- CamelCase alias
                    TO_CHAR(t.transaction_date, 'YYYY-MM-DD') AS "transactionDate"  -- CamelCase alias
                FROM transactions t
                WHERE t.category_id = cat.id
                    AND t.user_id = b.user_id
                ORDER BY t.transaction_date DESC
                LIMIT 3
            ) AS transaction_data
        ),
        '[]'::json
    ) AS recent_transactions

FROM budgets b
    JOIN categories cat ON b.category_id = cat.id
    JOIN color_tag ct ON b.color_tag_id = ct.id
    LEFT JOIN (
    SELECT
        category_id,
        user_id,
        SUM(amount) AS total_spent
    FROM transactions
    WHERE type = 'EXPENSE'
    GROUP BY category_id, user_id
) AS category_totals ON cat.id = category_totals.category_id
    AND b.user_id = category_totals.user_id
WHERE b.user_id = :userId
ORDER BY b.id;
    """;
    }

    @SuppressWarnings("unchecked")
    private List<Object[]> executeNativeQuery(String sql, Long userId) {
        return entityManager.createNativeQuery(sql)
                .setParameter("userId", userId)
                .getResultList();
    }

    private List<BudgetOverview> mapRowsToBudgetOverviews(List<Object[]> rows) {
        List<BudgetOverview> results = new ArrayList<>();
        for (Object[] row : rows) {
            if (isInvalidRow(row)) {
                continue;
            }
            results.add(mapRowToBudgetOverview(row));
        }
        return results;
    }

    private boolean isInvalidRow(Object[] row) {
        return row == null || row.length < 7;
    }

    private BudgetOverview mapRowToBudgetOverview(Object[] row) {
        BudgetOverview dto = new BudgetOverview();
        setBudgetId(dto, row[0]);
        setMaxSpending(dto, row[1]);
        setBudgetCreatedAt(dto, row[2]);
        setCategoryFromJson(dto, row[3]);
        setColorTagFromJson(dto, row[4]);
        setTotalSpent(dto, row[5]);
        setRecentTransactionsFromJson(dto, row[6]);
        return dto;
    }

    private void setBudgetId(BudgetOverview dto, Object value) {
        dto.setBudgetId(value != null ? ((Number) value).longValue() : null);
    }

    private void setMaxSpending(BudgetOverview dto, Object value) {
        if (value == null) return;

        if (value instanceof Double doubleValue) {
            dto.setMaxSpending(BigDecimal.valueOf(doubleValue));
        } else if (value instanceof BigDecimal bigDecimalValue) {
            dto.setMaxSpending(bigDecimalValue);
        }
    }

    private void setBudgetCreatedAt(BudgetOverview dto, Object value) {
        dto.setBudgetCreatedAt(value != null ? ((Date) value).toLocalDate() : null);
    }


    private void setColorTagFromJson(BudgetOverview dto, Object value) {
        if (value == null) return;
        try {
            String json = cleanJsonString(value.toString());
            json = json.replace("\"hex_code\"", "\"hexCode\"");
            BudgetOverview.ColorTagDto colorTagDto =
                    objectMapper.readValue(json, BudgetOverview.ColorTagDto.class);
            dto.setColorTag(colorTagDto);
        } catch (Exception e) {
            logError("Error parsing color tag JSON: " + value, e);
            dto.setColorTag(null);
        }
    }

    private void setTotalSpent(BudgetOverview dto, Object value) {
        if (value == null) return;

        if (value instanceof Double doubleValue) {
            dto.setTotalSpent(BigDecimal.valueOf(doubleValue));
        } else if (value instanceof BigDecimal bigDecimalValue) {
            dto.setTotalSpent(bigDecimalValue);
        }
    }

    private void setCategoryFromJson(BudgetOverview dto, Object value) {
        if (value == null) return;
        try {
            String json = cleanJsonString(value.toString());
            BudgetOverview.CategoryDto categoryDto =
                    objectMapper.readValue(json, BudgetOverview.CategoryDto.class);
            dto.setCategory(categoryDto);
        } catch (Exception e) {
            logError("Error parsing category JSON: " + value, e);
            dto.setCategory(null);
        }
    }


    private void setRecentTransactionsFromJson(BudgetOverview dto, Object value) {
        List<BudgetOverview.TransactionDto> transactions = new ArrayList<>();

        if (value == null) {
            dto.setRecentTransactions(transactions);
            return;
        }

        try {
            String json = cleanJsonString(value.toString());
            transactions = objectMapper.readValue(
                    json,
                    new TypeReference<List<BudgetOverview.TransactionDto>>() {}
            );
        } catch (Exception e) {
            logError("Failed to deserialize transactions JSON: " + value, e);
        }
        dto.setRecentTransactions(transactions);
    }

    private String cleanJsonString(String json) {
        return json.replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\"{", "{")
                .replace("}\"", "}")
                .replace("\"\"", "\"");
    }

    private void logDebug(String message) {
        System.out.println("DEBUG: " + message);
    }

    private void logError(String message, Exception e) {
        System.err.println("ERROR: " + message);
        e.printStackTrace();
    }



    //needs refactoring
    @Override
    public BudgetColorSummary getBudgetColorSummary(Long userId) {
        String sql = buildColorSummarySql();
        List<Object[]> results = executeColorSummaryQuery(sql, userId);

        if (results.isEmpty()) {
            return new BudgetColorSummary(); // Returns a new instance with default empty lists
        } else {
            for (Object[] row : results) {
            }
        }
        return mapToBudgetColorSummary(results);
    }

    private String buildColorSummarySql() {
        return """
                WITH user_budgets AS (
                            SELECT
                                b.id AS budget_id,
                                b.max_spending,
                                b.category_id,
                                ct.id AS color_tag_id,
                                ct.hex_code,
                                ct.label
                            FROM budgets b
                            JOIN color_tag ct ON b.color_tag_id = ct.id
                            WHERE b.user_id = :userId
                        ),
                        category_spending AS (
                            SELECT
                                t.category_id,
                                COALESCE(SUM(t.amount), 0) AS total_spent
                            FROM transactions t
                            WHERE t.user_id = :userId
                            AND t.type = 'EXPENSE'
                            GROUP BY t.category_id
                        ),
                        combined AS (
                            SELECT
                                ub.category_id,
                                ub.color_tag_id,
                                ub.hex_code,
                                ub.label,
                                COALESCE(cs.total_spent, 0) AS total_color_spent,
                                ub.max_spending AS category_limit
                            FROM user_budgets ub
                            LEFT JOIN category_spending cs ON ub.category_id = cs.category_id
                        ),
                        totals AS (
                            SELECT\s
                                COALESCE(SUM(total_color_spent), 0) AS total_spent,
                                COALESCE(SUM(category_limit), 0) AS total_limit
                            FROM combined
                        )
                        SELECT
                            totals.total_spent::numeric AS total_spent,
                            totals.total_limit::numeric AS total_limit,
                            COALESCE(
                                (SELECT\s
                                    json_agg(json_build_object(
                                        'percentage',\s
                                        ROUND(
                                            CASE\s
                                                WHEN totals.total_spent = 0 THEN 0
                                                ELSE (c.total_color_spent * 100.0) / totals.total_spent
                                            END,\s
                                        2),
                                        'category', json_build_object(
                                            'hexCode', c.hex_code,
                                            'label', c.label
                                        )
                                    ))
                                 FROM combined c),
                                '[]'::json
                            ) AS color_segments
                        FROM totals;
    """;
    }
    @SuppressWarnings("unchecked")
    private List<Object[]> executeColorSummaryQuery(String sql, Long userId) {
        return entityManager.createNativeQuery(sql)
                .setParameter("userId", userId)
                .getResultList();
    }

    private BudgetColorSummary mapToBudgetColorSummary(List<Object[]> results) {
        if (results.isEmpty()) {
            return new BudgetColorSummary();
        }
        return mapResultRowToSummary(results.get(0));
    }

    private BudgetColorSummary mapResultRowToSummary(Object[] row) {
        BudgetColorSummary summary = new BudgetColorSummary();
        setTotalSpent(summary, row[0]);
        setTotalLimit(summary, row[1]);
        setColorSegments(summary, row[2]);
        return summary;
    }

    private void setTotalSpent(BudgetColorSummary summary, Object value) {
        if (value instanceof BigDecimal) {
            summary.setTotalSpent((BigDecimal) value);
        }
    }

    private void setTotalLimit(BudgetColorSummary summary, Object value) {
        if (value instanceof BigDecimal) {
            summary.setTotalLimit((BigDecimal) value);
        }
    }

    private void setColorSegments(BudgetColorSummary summary, Object value) {
        try {
            String json = value.toString();
            List<BudgetColorSummary.ColorSegmentDTO> segments = objectMapper.readValue(
                    json,
                    new TypeReference<>() {}
            );

            for (BudgetColorSummary.ColorSegmentDTO segment : segments) {
                if (segment.getCategory() != null && segment.getCategory().getHexCode() == null) {
                } else {
                    System.err.println("DEBUG: hexCode found: " + segment.getCategory().getHexCode());
                }
            }
            summary.setColorSegments(segments);
        } catch (Exception e) {
            handleJsonError("color_segments", value.toString(), e);
            summary.setColorSegments(new ArrayList<>());
        }
    }

    private void handleJsonError(String fieldName, String json, Exception e) {
        System.err.printf("ERROR: Failed to parse %s JSON: %s%n", fieldName, json);
        e.printStackTrace();
    }


    private void checkBudgetEditMaxSpendingMustNotBeLessThanCurrentSpent(Double currentSpent, Double newMaxSpent) {
        if(Double.compare(newMaxSpent, currentSpent) < 0) {
            throw new BudgetEditCheckException("The new budget spending limit must not be less than the total amount already spent.");
        }
    }

}
