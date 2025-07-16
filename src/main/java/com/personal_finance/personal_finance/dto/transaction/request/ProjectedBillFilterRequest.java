package com.personal_finance.personal_finance.dto.transaction.request;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
@Schema(description = "Request DTO for filtering and projecting recurring bills")
public record ProjectedBillFilterRequest(
        @Parameter(description = "Search keyword for bill title (recipient/sender name).")
        String searchKeyword,

        @Parameter(description = "Start date for projecting recurring bill instances (inclusive).")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate projectedStartDate,

        @Parameter(description = "End date for projecting recurring bill instances (inclusive).")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate projectedEndDate,

        @Parameter(description = "Minimum amount for projected bills.")
        BigDecimal minAmount,

        @Parameter(description = "Maximum amount for projected bills.")
        BigDecimal maxAmount,

        @Parameter(description = "Start date for calculating 'Paid Bills Value' (inclusive).")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                LocalDate paidStartDate,

        @Parameter(description = "End date for calculating 'Paid Bills Value' (inclusive).")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate paidEndDate
) {
}