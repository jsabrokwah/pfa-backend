package com.personal_finance.personal_finance.dto.transaction.response;

import lombok.Builder;
import org.springframework.data.domain.Page;

@Builder
public record ProjectedBillsResponseDto(
        Page<ProjectedBillDto> projectedBills,
        ProjectedBillsSummaryDto summary
) {
}