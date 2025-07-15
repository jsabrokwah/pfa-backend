package com.personal_finance.personal_finance.service.transaction.impl;

import com.personal_finance.personal_finance.dto.transaction.request.TransactionCreationRequest;
import com.personal_finance.personal_finance.dto.transaction.response.CustomApiResponse;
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


    /**
     * Retrieves a paginated and sortable list of transactions for the currently authenticated user,
     * with optional filtering.
     *
     * @param transactionType Optional. The type of transaction to filter by.
     * @param categoryIds Optional. A list of category IDs to filter by.
     * @param searchKeyword Optional. A keyword to search in recipient/sender name.
     * @param pageable Pagination and sorting information.
     * @return A Page of TransactionResponseDto.
     */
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


    private String storeImage(MultipartFile file) throws IOException {

        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);

        Files.copy(file.getInputStream(), filePath);


        return "/" + Paths.get(uploadDir).getFileName().toString() + "/" + fileName;
    }
}
