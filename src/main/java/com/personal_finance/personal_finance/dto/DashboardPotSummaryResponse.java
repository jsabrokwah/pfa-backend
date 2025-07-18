package com.personal_finance.personal_finance.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardPotSummaryResponse(
        BigDecimal totalSaved,
        List<PotSummaryResponse> pots
) {
}
