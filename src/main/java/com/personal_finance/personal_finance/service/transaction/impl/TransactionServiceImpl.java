package com.personal_finance.personal_finance.service.transaction.impl;

import com.personal_finance.personal_finance.dto.transaction.request.TransactionCreationRequest;
import com.personal_finance.personal_finance.dto.transaction.request.TransactionUpdateRequest;
import com.personal_finance.personal_finance.dto.transaction.response.CustomApiResponse;
import com.personal_finance.personal_finance.dto.transaction.response.TransactionDataResponse;
import com.personal_finance.personal_finance.dto.transaction.response.TransactionResponse;
import com.personal_finance.personal_finance.entity.Category;
import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.entity.transaction.Transaction;
import com.personal_finance.personal_finance.enums.transaction.TransactionType;
import com.personal_finance.personal_finance.exception.ResourceNotFoundException;
import com.personal_finance.personal_finance.mapper.transaction.TransactionMapper;
import com.personal_finance.personal_finance.repository.CategoryRepository;
import com.personal_finance.personal_finance.repository.transaction.TransactionRepository;
import com.personal_finance.personal_finance.repository.transaction.specification.TransactionSpecification;
import com.personal_finance.personal_finance.security.UserAuthHelperService;
import com.personal_finance.personal_finance.service.transaction.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class TransactionServiceImpl implements TransactionService {

    private final UserAuthHelperService authService;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final UserAuthHelperService userAuthHelperService;

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    @Override
    public CustomApiResponse<TransactionResponse> createTransaction(TransactionCreationRequest requestBody) {
        User user = authService.getCurrentUser();

        Category category = categoryRepository.findById(requestBody.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + requestBody.categoryId()));

        String transactionImageUrl = null;
        if (requestBody.transactionImageFile() != null && !requestBody.transactionImageFile().isEmpty()) {
            try {
                transactionImageUrl = storeImage(requestBody.transactionImageFile());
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
        TransactionResponse response = TransactionMapper.toResponse(createdTransaction);
        return CustomApiResponse.success(response);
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

        Page<Transaction> transactionsPage = transactionRepository.findAll(specification, pageable);

        return transactionsPage.map(TransactionMapper::toResponse);
    }

    @Override
    public TransactionResponse getUserTransactionById(Long transactionId) {
        User currentUser = userAuthHelperService.getCurrentUser();
        Transaction transaction = transactionRepository.findByIdAndUser(transactionId, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with ID: " + transactionId));
        return TransactionMapper.toResponse(transaction);
    }

    @Override
    public CustomApiResponse<TransactionResponse> updateTransaction(Long transactionId, TransactionUpdateRequest updateRequest) {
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
            Category newCategory = categoryRepository.findByUserAndId(currentUser, updateRequest.categoryId())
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
            deleteImage(existingTransaction.getTransactionImage());
            existingTransaction.setTransactionImage(null);
        }

        if (updateRequest.transactionImageFile() != null && !updateRequest.transactionImageFile().isEmpty()) {
            deleteImage(existingTransaction.getTransactionImage());
            try {
                String newImageUrl = storeImage(updateRequest.transactionImageFile());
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

        Transaction updatedTransaction = transactionRepository.save(existingTransaction);
        TransactionResponse responseDto = TransactionMapper.toResponse(updatedTransaction);
        return CustomApiResponse.success(responseDto);
    }

    @Override
    public void deleteTransaction(Long transactionId) {
        User currentUser = userAuthHelperService.getCurrentUser();
        Transaction transaction = transactionRepository.findByIdAndUser(transactionId, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with ID: " + transactionId));

        if (transaction.getTransactionImage() != null) {
            try {
                 deleteImage(transaction.getTransactionImage());
            } catch (Exception e) {
                throw new RuntimeException("Failed to delete transaction image: " + e.getMessage(), e);
            }
        }

        transactionRepository.delete(transaction);
    }

    @Override
    public TransactionDataResponse getTransactionData() {
        User currentUser = userAuthHelperService.getCurrentUser();

        BigDecimal totalIncome = transactionRepository.sumAmountByUserAndType(currentUser, TransactionType.INCOME);

        BigDecimal totalExpense = transactionRepository.sumAmountByUserAndType(currentUser, TransactionType.EXPENSE);

        BigDecimal balance = totalIncome.subtract(totalExpense);

        return new TransactionDataResponse(
                balance,
                totalIncome,
                totalExpense
        );
    }


    private String storeImage(MultipartFile file) throws IOException {

        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);

        Files.copy(file.getInputStream(), filePath);


        return "/" + Paths.get(uploadDir).getFileName().toString() + "/" + fileName;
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
}
