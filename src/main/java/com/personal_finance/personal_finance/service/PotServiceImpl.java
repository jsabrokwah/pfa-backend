package com.personal_finance.personal_finance.service;

import com.personal_finance.personal_finance.dto.request.PotRequest;
import com.personal_finance.personal_finance.dto.transaction.response.PotResponse;
import com.personal_finance.personal_finance.entity.ColorTag;
import com.personal_finance.personal_finance.entity.Pot;
import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.enums.PotStatus;
import com.personal_finance.personal_finance.enums.transaction.TransactionType;
import com.personal_finance.personal_finance.exception.DuplicatePotException;
import com.personal_finance.personal_finance.exception.InsufficientFundsException;
import com.personal_finance.personal_finance.exception.ResourceNotFoundException;
import com.personal_finance.personal_finance.mapper.PotMapper;
import com.personal_finance.personal_finance.repository.PotRepository;
import com.personal_finance.personal_finance.repository.UserRepository;
import com.personal_finance.personal_finance.service.transaction.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PotServiceImpl implements PotService{

    private final PotRepository potRepository;
    private final UserRepository userRepository;
    private final PotMapper potMapper;
    private final UserService userService;
    private final ColorTagService colorTagService;
    private final TransactionService transactionService;

    @Transactional
    public PotResponse createPot(PotRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        if (potRepository.findByNameAndUser_Id(request.name(), userId).isPresent()) {
            throw new DuplicatePotException("Pot with name '" + request.name() + "' already exists for this user.");
        }

        ColorTag colorTag = colorTagService.getColorTagById(request.colorTagId());

        Pot pot = potMapper.toEntity(request);
        pot.setUser(user);
        pot.setColorTag(colorTag);
        if (pot.getCurrentAmount() == null) {
            pot.setCurrentAmount(BigDecimal.ZERO);
        }

        Pot savedPot = potRepository.save(pot);
        log.info("Pot '{}' created for user ID {}.", savedPot.getName(), userId);
        return potMapper.toDto(savedPot);
    }

    @Transactional(readOnly = true)
    public PotResponse getPotById(Long potId, Long userId) {
        Pot pot = potRepository.findByIdAndUser_Id(potId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Pot not found with ID: " + potId + " or does not belong to user."));

        log.debug("Pot {} retrieved for user ID {}.", potId, userId);
        return potMapper.toDto(pot);
    }

    @Transactional(readOnly = true)
    public List<PotResponse> getAllPots(Long userId) {
        List<Pot> pots = potRepository.findByUser_Id(userId);
        log.debug("Retrieved {} pots for user ID {}.", pots.size(), userId);
        return pots.stream()
                .map(potMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public PotResponse updatePot(Long potId, PotRequest request, Long userId) {
        Pot existingPot = potRepository.findByIdAndUser_Id(potId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Pot not found with ID: " + potId + " or does not belong to user."));

        if (!existingPot.getName().equals(request.name()) &&
                potRepository.findByNameAndUser_Id(request.name(), userId).isPresent()) {
            throw new DuplicatePotException("Pot with name '" + request.name() + "' already exists for this user.");
        }

        ColorTag colorTag = colorTagService.getColorTagById(request.colorTagId());

        existingPot.setName(request.name());
        existingPot.setTargetAmount(request.targetAmount());
        existingPot.setColorTag(colorTag);
        existingPot.setStartDate(request.startDate());
        existingPot.setEndDate(request.endDate());
        existingPot.setStatus(request.status());

        Pot updatedPot = potRepository.save(existingPot);
        log.info("Pot {} updated for user ID {}.", potId, userId);
        return potMapper.toDto(updatedPot);
    }

    @Transactional
    public void deletePot(Long potId, Long userId) {
        Pot potToDelete = potRepository.findByIdAndUser_Id(potId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Pot not found with ID: " + potId + " or does not belong to user."));

        if (potToDelete.getCurrentAmount().compareTo(BigDecimal.ZERO) > 0) {
            transactionService.createPotTransaction(TransactionType.INCOME, potToDelete.getCurrentAmount(), potToDelete.getName());
//            userService.updateBalance(userId, potToDelete.getCurrentAmount()); // Add funds back to user's main balance
            log.info("Moved remaining {} from pot {} back to user {}'s main balance before deletion.",
                    potToDelete.getCurrentAmount(), potId, userId);
        }


        potRepository.delete(potToDelete);
        log.info("Pot {} deleted for user ID {}.", potId, userId);
    }

    @Transactional
    public PotResponse addFundsToPot(Long potId, Long userId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount to add must be positive.");
        }

        Pot pot = potRepository.findByIdAndUser_Id(potId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Pot not found with ID: " + potId + " or does not belong to user."));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId)); // Should not happen if pot exists for user

        if (user.getCurrentBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds in your main balance to add to this pot.");
        }

//        userService.updateBalance(userId, amount.negate());
        transactionService.createPotTransaction(TransactionType.EXPENSE, amount, pot.getName());
        pot.setCurrentAmount(pot.getCurrentAmount().add(amount));

        if (pot.getCurrentAmount().compareTo(pot.getTargetAmount()) >= 0) {
            pot.setStatus(PotStatus.COMPLETED);
            log.info("Pot {} for user {} completed as target amount reached.", potId, userId);
        }

        Pot updatedPot = potRepository.save(pot);
        log.info("Added {} to pot {} for user ID {}. New pot balance: {}", amount, potId, userId, updatedPot.getCurrentAmount());
        return potMapper.toDto(updatedPot);
    }

    @Transactional
    public PotResponse withdrawFundsFromPot(Long potId, Long userId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount to withdraw must be positive.");
        }

        Pot pot = potRepository.findByIdAndUser_Id(potId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Pot not found with ID: " + potId + " or does not belong to user."));

        if (pot.getCurrentAmount().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds in pot " + pot.getName() + " to withdraw.");
        }

//        userService.updateBalance(userId, amount);
        transactionService.createPotTransaction(TransactionType.INCOME, amount, pot.getName());
        pot.setCurrentAmount(pot.getCurrentAmount().subtract(amount));

        if (pot.getStatus() == PotStatus.COMPLETED && pot.getCurrentAmount().compareTo(pot.getTargetAmount()) < 0) {
            pot.setStatus(PotStatus.ACTIVE);
            log.info("Pot {} for user {} reverted to ACTIVE status.", potId, userId);
        }

        Pot updatedPot = potRepository.save(pot);
        log.info("Withdrew {} from pot {} for user ID {}. New pot balance: {}", amount, potId, userId, updatedPot.getCurrentAmount());
        return potMapper.toDto(updatedPot);
    }


    // Helper method for @PreAuthorize checks in controllers
    @Transactional(readOnly = true)
    public boolean isOwner(Long potId, Long userId) {
        return potRepository.findByIdAndUser_Id(potId, userId).isPresent();
    }
}