package com.personal_finance.personal_finance.service;

import com.personal_finance.personal_finance.dto.request.PotRequest;
import com.personal_finance.personal_finance.dto.transaction.response.PotResponse;
import com.personal_finance.personal_finance.entity.ColorTag;
import com.personal_finance.personal_finance.entity.Pot;
import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.enums.PotStatus;
import com.personal_finance.personal_finance.exception.DuplicatePotException;
import com.personal_finance.personal_finance.exception.InsufficientFundsException;
import com.personal_finance.personal_finance.exception.ResourceNotFoundException;
import com.personal_finance.personal_finance.mapper.PotMapper;
import com.personal_finance.personal_finance.repository.PotRepository;
import com.personal_finance.personal_finance.repository.UserRepository;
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
public class PotService {

    private final PotRepository potRepository;
    private final UserRepository userRepository; // To link pot to user
    private final PotMapper potMapper;
    private final UserService userService;
    private final ColorTagService colorTagService;

    @Transactional
    public PotResponse createPot(PotRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        // Optional: Check for duplicate pot name for the same user
        if (potRepository.findByNameAndUser_Id(request.name(), userId).isPresent()) {
            throw new DuplicatePotException("Pot with name '" + request.name() + "' already exists for this user.");
        }

        ColorTag colorTag = colorTagService.getColorTagById(request.colorTagId());

        Pot pot = potMapper.toEntity(request);
        pot.setUser(user);
        pot.setColorTag(colorTag);
        // currentAmount is initialized to 0.00 in @PrePersist in Pot entity,
        // or ensure it's explicitly set to 0 here if not using @PrePersist for it.
        if (pot.getCurrentAmount() == null) {
            pot.setCurrentAmount(BigDecimal.ZERO);
        }
        // Status is set from request or defaulted in @PrePersist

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

        // Optional: Check for duplicate name if the name is being changed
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

        // TODO: Important: Handle funds remaining in the pot before deletion.
        // Option 1 (Recommended): Move remaining funds back to user's main balance.
        if (potToDelete.getCurrentAmount().compareTo(BigDecimal.ZERO) > 0) {
            userService.updateBalance(userId, potToDelete.getCurrentAmount()); // Add funds back to user's main balance
            log.info("Moved remaining {} from pot {} back to user {}'s main balance before deletion.",
                    potToDelete.getCurrentAmount(), potId, userId);
        }
        // Option 2: Disallow deletion if funds exist (throw an error).
        // Option 3: Simply delete the pot and effectively "lose" the funds (NOT RECOMMENDED).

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

        // Deduct from user's main balance
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId)); // Should not happen if pot exists for user

        if (user.getCurrentBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds in your main balance to add to this pot.");
        }

        userService.updateBalance(userId, amount.negate()); // Deduct from user's balance
        pot.setCurrentAmount(pot.getCurrentAmount().add(amount)); // Add to pot's balance

        // Optional: Update pot status if target reached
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

        // Add to user's main balance
        userService.updateBalance(userId, amount); // Add funds to user's main balance
        pot.setCurrentAmount(pot.getCurrentAmount().subtract(amount)); // Deduct from pot's balance

        // Optional: Revert status if funds fall below target after withdrawal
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