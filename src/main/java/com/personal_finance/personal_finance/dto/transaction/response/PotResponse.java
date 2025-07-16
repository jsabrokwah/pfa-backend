package com.personal_finance.personal_finance.dto.transaction.response;


import com.personal_finance.personal_finance.enums.PotStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PotResponse(
        Long id,
        Long userId, // To indicate which user this pot belongs to
        String name,
        BigDecimal targetAmount,
        BigDecimal currentAmount,
        com.personal_finance.personal_finance.entity.ColorTag colorTag,
        LocalDateTime startDate,
        LocalDateTime endDate,
        PotStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}