package com.personal_finance.personal_finance.service;

import com.personal_finance.personal_finance.dto.request.PotRequest;
import com.personal_finance.personal_finance.dto.transaction.response.PotResponse;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

public interface PotService {
    @Transactional
    PotResponse createPot(PotRequest request, Long userId);

    @Transactional(readOnly = true)
    PotResponse getPotById(Long potId, Long userId);

    @Transactional(readOnly = true)
    List<PotResponse> getAllPots(Long userId);

    @Transactional
    PotResponse updatePot(Long potId, PotRequest request, Long userId);

    @Transactional
    void deletePot(Long potId, Long userId);

    @Transactional
    PotResponse addFundsToPot(Long potId, Long userId, BigDecimal amount);

    @Transactional
    PotResponse withdrawFundsFromPot(Long potId, Long userId, BigDecimal amount);

    @Transactional(readOnly = true)
    boolean isOwner(Long potId, Long userId);
}