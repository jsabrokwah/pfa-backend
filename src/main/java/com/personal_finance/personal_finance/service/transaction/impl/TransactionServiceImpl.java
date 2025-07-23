package com.personal_finance.personal_finance.service.transaction.impl;

import com.personal_finance.personal_finance.dto.transaction.request.ProjectedBillFilterRequest;
import com.personal_finance.personal_finance.dto.transaction.request.TransactionCreationRequest;
import com.personal_finance.personal_finance.dto.transaction.request.TransactionUpdateRequest;
import com.personal_finance.personal_finance.dto.transaction.response.*;
import com.personal_finance.personal_finance.entity.Budget;
import com.personal_finance.personal_finance.entity.Category;
import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.entity.transaction.Transaction;
import com.personal_finance.personal_finance.enums.transaction.TransactionType;
import com.personal_finance.personal_finance.exception.InsufficientFundsException;
import com.personal_finance.personal_finance.exception.ResourceNotFoundException;
import com.personal_finance.personal_finance.exception.transaction.DuplicateResourceException;
import com.personal_finance.personal_finance.mapper.transaction.TransactionMapper;
import com.personal_finance.personal_finance.repository.BudgetRepository;
import com.personal_finance.personal_finance.repository.CategoryRepository;
import com.personal_finance.personal_finance.repository.UserRepository;
import com.personal_finance.personal_finance.repository.transaction.TransactionRepository;
import com.personal_finance.personal_finance.repository.transaction.specification.TransactionSpecification;
import com.personal_finance.personal_finance.security.UserAuthHelperService;
import com.personal_finance.personal_finance.service.transaction.TransactionService;
import com.personal_finance.personal_finance.utils.TransactionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class TransactionServiceImpl implements TransactionService {

    private final UserAuthHelperService authService;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final UserAuthHelperService userAuthHelperService;
    private final UserRepository userRepository;
    private final S3ImageUploadService imageUpload;
    private final BudgetRepository budgetRepository;

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    @Transactional
    @Override
    public TransactionResponse createTransaction(TransactionCreationRequest requestBody) {
        User user = authService.getCurrentUser();

        Category category = categoryRepository.findById(requestBody.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + requestBody.categoryId()));

        if( requestBody.transactionType() == null) {
            throw new IllegalArgumentException("Transaction type must be specified");
        }


        BigDecimal newBalance = getNewBalance(requestBody.transactionType(), user, requestBody.amount());

        if(requestBody.transactionType() == TransactionType.EXPENSE) {
            try {
                Budget budget = budgetRepository.findByUserAndCategory(user, category);
                if(budget != null){
                    if(budget.getTotalSpent() >= budget.getMaxSpending()){
                        throw new IllegalArgumentException("Budget limit exceeded for budget ID: " + requestBody.budgetId());
                    }

                    double newSpentAmount = budget.getTotalSpent() + requestBody.amount().doubleValue();
                    if (newSpentAmount > budget.getMaxSpending()) {
                        throw new IllegalArgumentException("Budget limit of " + budget.getMaxSpending() +" exceeded for budget.");
                    }
                    budget.setTotalSpent(newSpentAmount);
                    budgetRepository.save(budget);
                }
            }catch(Exception e) {
                throw new DuplicateResourceException("There are multiple budgets with this category" + e.getMessage());
            }


        }


        String transactionImageUrl = null;
        if (requestBody.transactionImageFile() != null && !requestBody.transactionImageFile().isEmpty()) {
            try {
                transactionImageUrl = imageUpload.saveImage(requestBody.transactionImageFile(), uploadDir);
            } catch (IOException e) {
                throw new RuntimeException("Failed to store transaction image: " + e.getMessage(), e);
            }
        }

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
                .transactionImage(transactionImageUrl)
                .build();

        Transaction createdTransaction = transactionRepository.save(transaction);
        user.setCurrentBalance(newBalance);
        userRepository.save(user);
        return TransactionMapper.toResponse(createdTransaction);
    }


    @Override
    public Page<TransactionResponse> getTransactions(
            TransactionType transactionType,
            List<Long> categoryIds,
            String searchKeyword,
            Pageable pageable) {


        User currentUser = userAuthHelperService.getCurrentUser();

        Specification<Transaction> specification = TransactionSpecification.filterTransactions(
                currentUser,
                transactionType,
                categoryIds,
                searchKeyword
        );

        Pageable sortedPageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.ASC, "id")
        );

        Page<Transaction> transactionsPage = transactionRepository.findAll(specification, sortedPageable);

        return transactionsPage.map(TransactionMapper::toResponse);
    }

    @Override
    public TransactionResponse getUserTransactionById(Long transactionId) {
        User currentUser = userAuthHelperService.getCurrentUser();
        Transaction transaction = transactionRepository.findByIdAndUser(transactionId, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with ID: " + transactionId));
        return TransactionMapper.toResponse(transaction);
    }

    @Transactional
    @Override
    public TransactionResponse updateTransaction(Long transactionId, TransactionUpdateRequest updateRequest) {
        User currentUser = userAuthHelperService.getCurrentUser();
        Transaction existingTransaction = transactionRepository.findByIdAndUser(transactionId, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with ID: " + transactionId));



        if (updateRequest.recipientSender() != null) {
            existingTransaction.setRecipientSender(updateRequest.recipientSender());
        }

        if (updateRequest.transactionType() != null) {
            existingTransaction.setType(updateRequest.transactionType());
        }

        if (updateRequest.categoryId() != null) {
            Category newCategory = categoryRepository.findById(updateRequest.categoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + updateRequest.categoryId()));
            existingTransaction.setCategory(newCategory);
        }

        if (updateRequest.amount() != null) {
            existingTransaction.setAmount(updateRequest.amount());
        }

        if (updateRequest.transactionDate() != null) {
            existingTransaction.setTransactionDate(updateRequest.transactionDate());
        }


        if (updateRequest.removeExistingImage() != null && updateRequest.removeExistingImage()) {
            existingTransaction.setTransactionImage(null);
        }

        if (updateRequest.transactionImageFile() != null && !updateRequest.transactionImageFile().isEmpty()) {

            try {
                String newImageUrl = imageUpload.saveImage(updateRequest.transactionImageFile(), uploadDir);
                existingTransaction.setTransactionImage(newImageUrl);
            } catch (IOException e) {
                throw new RuntimeException("Failed to store new transaction image: " + e.getMessage(), e);
            }
        }

        if (updateRequest.isRecurring() != null) {
            existingTransaction.setRecurring(updateRequest.isRecurring());
        }

        if (existingTransaction.isRecurring()) {
            if (updateRequest.frequency() != null) {
                existingTransaction.setFrequency(updateRequest.frequency());
            }
            if (updateRequest.endDate() != null) {
                existingTransaction.setEndDate(updateRequest.endDate());
            }
        } else {
            if (updateRequest.isRecurring() != null && !updateRequest.isRecurring()) {
                existingTransaction.setFrequency(null);
                existingTransaction.setEndDate(null);
            }
            if (updateRequest.frequency() != null) {
                existingTransaction.setFrequency(null);
            }
            if (updateRequest.endDate() != null) {
                existingTransaction.setEndDate(null);
            }
        }

        BigDecimal newBalance = getNewBalance(existingTransaction.getType(), currentUser, updateRequest.amount() != null ? updateRequest.amount() : existingTransaction.getAmount());

        Transaction updatedTransaction = transactionRepository.save(existingTransaction);
        currentUser.setCurrentBalance(newBalance);
        userRepository.save(currentUser);
        return TransactionMapper.toResponse(updatedTransaction);
    }

    @Transactional
    @Override
    public void deleteTransaction(Long transactionId) {
        User currentUser = userAuthHelperService.getCurrentUser();
        Transaction transaction = transactionRepository.findByIdAndUser(transactionId, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with ID: " + transactionId));

        if(transaction.getType() == TransactionType.INCOME) {
            currentUser.setCurrentBalance(currentUser.getCurrentBalance().subtract(transaction.getAmount()));
        } else if (transaction.getType() == TransactionType.EXPENSE) {
            currentUser.setCurrentBalance(currentUser.getCurrentBalance().add(transaction.getAmount()));
        }

        transactionRepository.delete(transaction);
        userRepository.save(currentUser);
    }

    @Override
    public TransactionDataResponse getTransactionData() {
        return getTransactionBalance();
    }

    @Override
    public ProjectedBillsResponseDto getProjectedRecurringBills(ProjectedBillFilterRequest filterRequest, Pageable pageable) {
        User currentUser = userAuthHelperService.getCurrentUser();

        List<Transaction> recurringTransactions = transactionRepository.findByUserAndIsRecurringTrue(currentUser);

        LocalDate projectedStartDate = filterRequest.projectedStartDate() != null ? filterRequest.projectedStartDate() : LocalDate.now();
        LocalDate projectedEndDate = filterRequest.projectedEndDate() != null ? filterRequest.projectedEndDate() : LocalDate.now().plusYears(1);

        List<ProjectedBillDto> allProjectedBills = TransactionUtil.generateProjectedInstances(
                recurringTransactions,
                projectedStartDate,
                projectedEndDate
        );

        List<ProjectedBillDto> filteredProjectedBills = allProjectedBills.stream()
                .filter(bill -> {
                    boolean matches = true;

                    if (filterRequest.searchKeyword() != null && !filterRequest.searchKeyword().isBlank()) {
                        matches = matches && bill.billTitle().toLowerCase().contains(filterRequest.searchKeyword().toLowerCase());
                    }

                    if (filterRequest.minAmount() != null && bill.amount().compareTo(filterRequest.minAmount()) < 0) {
                        matches = false;
                    }
                    if (filterRequest.maxAmount() != null && bill.amount().compareTo(filterRequest.maxAmount()) > 0) {
                        matches = false;
                    }
                    return matches;
                })
                .collect(Collectors.toList());


        ProjectedBillsSummaryDto summary = calculateProjectedBillsSummary(
                allProjectedBills,
                currentUser,
                filterRequest.paidStartDate() != null ? filterRequest.paidStartDate() : LocalDate.now().minusMonths(3),
                filterRequest.paidEndDate() != null ? filterRequest.paidEndDate() : LocalDate.now().plusYears(1)
        );

        if (pageable.getSort().isSorted()) {
            for (Sort.Order order : pageable.getSort()) {
                Comparator<ProjectedBillDto> comparator = switch (order.getProperty()) {
                    case "billTitle" -> Comparator.comparing(ProjectedBillDto::billTitle);
                    case "dueDate" -> Comparator.comparing(ProjectedBillDto::dueDate);
                    case "amount" -> Comparator.comparing(ProjectedBillDto::amount);
                    default -> null;
                };
                if (comparator != null) {
                    filteredProjectedBills.sort(order.isAscending() ? comparator : comparator.reversed());
                }
            }
        } else {
            filteredProjectedBills.sort(Comparator.comparing(ProjectedBillDto::dueDate));
        }


        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), filteredProjectedBills.size());
        Page<ProjectedBillDto> projectedBillsPage = new PageImpl<>(
                filteredProjectedBills.subList(start, end),
                pageable,
                filteredProjectedBills.size()
        );

        return ProjectedBillsResponseDto.builder()
                .projectedBills(projectedBillsPage)
                .summary(summary)
                .build();
    }


    private static BigDecimal getNewBalance(TransactionType transactionType, User user, BigDecimal amount) {
        BigDecimal newBalance = user.getCurrentBalance();
        if (transactionType == TransactionType.INCOME) {
            newBalance = newBalance.add(amount);
        } else if (transactionType == TransactionType.EXPENSE) {
            if (amount.compareTo(newBalance) > 0) {
                throw new IllegalArgumentException("Expense amount exceeds available balance");
            }
            newBalance = newBalance.subtract(amount);
        }
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientFundsException("Insufficient balance. New balance cannot be negative.");
        }
        return newBalance;
    }


    private ProjectedBillsSummaryDto calculateProjectedBillsSummary(
            List<ProjectedBillDto> allProjectedBills,
            User currentUser,
            LocalDate paidStartDate,
            LocalDate paidEndDate) {

        BigDecimal dueBillsValue = BigDecimal.ZERO;
        BigDecimal totalUpcomingBills = BigDecimal.ZERO;
        BigDecimal paidBillsValue = BigDecimal.ZERO;
        int dueBillsCount = 0;
        int totalUpcomingBillsCount = 0;
        int paidBillsCount = 0;

        LocalDate today = LocalDate.now();
        LocalDate sevenDaysFromNow = today.plusDays(7);


        for (ProjectedBillDto bill : allProjectedBills) {
            if (bill.dueDate().isBefore(today) || bill.dueDate().isEqual(today)) {
                dueBillsValue = dueBillsValue.add(bill.amount());
                dueBillsCount += 1;
            } else if(bill.dueDate().isAfter(today) && !bill.dueDate().isAfter(sevenDaysFromNow)) {
                totalUpcomingBills = totalUpcomingBills.add(bill.amount());
                totalUpcomingBillsCount += 1;
            }
        }


        if (paidStartDate != null && paidEndDate != null) {
            List<Transaction> actualTransactionsInPaidPeriod = transactionRepository.findByUserAndTransactionDateBetween(
                    currentUser, paidStartDate, paidEndDate
            );


            List<Transaction> recurringTemplates = transactionRepository.findByUserAndIsRecurringTrue(currentUser);
            Set<String> recurringExpenseTitles = recurringTemplates.stream()
                    .map(Transaction::getRecipientSender)
                    .map(String::toLowerCase)
                    .collect(Collectors.toSet());

            for (Transaction actualTxn : actualTransactionsInPaidPeriod) {
                if (recurringExpenseTitles.contains(actualTxn.getRecipientSender().toLowerCase())) {
                    paidBillsValue = paidBillsValue.add(actualTxn.getAmount());
                    paidBillsCount += 1;
                }
            }

        }

        return ProjectedBillsSummaryDto.builder()
                .dueBillsValue(dueBillsValue)
                .paidBillsValue(paidBillsValue)
                .totalUpcomingBills(totalUpcomingBills)
                .dueBillsCount(dueBillsCount)
                .upcomingBillsCount(totalUpcomingBillsCount)
                .paidBillsCount(paidBillsCount)
                .build();
    }

    public TransactionDataResponse getTransactionBalance(){
        User currentUser = userAuthHelperService.getCurrentUser();

        BigDecimal totalIncome = transactionRepository.sumAmountByUserAndType(currentUser, TransactionType.INCOME);

        BigDecimal totalExpense = transactionRepository.sumAmountByUserAndType(currentUser, TransactionType.EXPENSE);

        BigDecimal balance = totalIncome.subtract(totalExpense);
        currentUser.setCurrentBalance(balance);
        userRepository.save(currentUser);

        return new TransactionDataResponse(
                balance,
                totalIncome,
                totalExpense
        );
    }

    private void deleteImage(String imageUrl) {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            try {
                Path uploadDirectoryPath = Paths.get(uploadDir).toAbsolutePath().normalize();
                String fileName = Paths.get(imageUrl).getFileName().toString();
                Path filePath = uploadDirectoryPath.resolve(fileName);

                if (Files.exists(filePath)) {
                    Files.delete(filePath);
                }
            } catch (IOException e) {
                System.err.println("Failed to delete old image file: " + imageUrl + " - " + e.getMessage());
            }
        }
    }

    @Override
    public void createPotTransaction(TransactionType transactionType, BigDecimal amount, String potName){
        User currentUser = userAuthHelperService.getCurrentUser();

        if (transactionType == null) {
            throw new IllegalArgumentException("Transaction type must be specified");
        }

        BigDecimal newBalance = getNewBalance(transactionType, currentUser, amount);

        Category potCategory = categoryRepository.findByName("Pot")
                .orElseGet(() -> categoryRepository.save(Category.builder()
                        .name("Pot")
                        .build()));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime twentySecondsAgo = now.minusSeconds(20);

        boolean isDuplicate = transactionRepository.existsDuplicateTransactionInTimeWindow(
                currentUser, potName, amount, potCategory, transactionType, twentySecondsAgo, now);

        if (isDuplicate) {
            return;
        }

        Transaction potTransaction = Transaction.builder()
                .user(currentUser)
                .recipientSender(potName)
                .amount(amount)
                .category(potCategory)
                .type(transactionType)
                .transactionDate(LocalDate.now())
                .isRecurring(false)
                .build();

        transactionRepository.save(potTransaction);
        currentUser.setCurrentBalance(newBalance);
        userRepository.save(currentUser);
    }
}
