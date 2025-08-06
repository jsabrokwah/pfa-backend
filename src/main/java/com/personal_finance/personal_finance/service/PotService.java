package com.personal_finance.personal_finance.service;

import com.personal_finance.personal_finance.dto.request.PotRequest;
import com.personal_finance.personal_finance.dto.transaction.response.PotResponse;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

public interface PotService {
    PotResponse createPot(PotRequest request);

    PotResponse getPotById(Long potId, Long userId);

    List<PotResponse> getAllPots(Long userId);

    PotResponse updatePot(Long potId, PotRequest request);

    void deletePot(Long potId, Long userId);

    PotResponse addFundsToPot(Long potId, Long userId, BigDecimal amount);

    PotResponse withdrawFundsFromPot(Long potId, Long userId, BigDecimal amount);

}