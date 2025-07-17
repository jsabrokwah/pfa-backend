package com.personal_finance.personal_finance.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class BudgetColorSummary {
    private BigDecimal totalSpent;
    private BigDecimal totalLimit;
    private List<ColorSegmentDTO> colorSegments;

    @Data
    public static class ColorSegmentDTO {
        private BigDecimal percentage;
        private ColorTagDTO category;

        @Data
        public static class ColorTagDTO {
            private String hexCode;
            private String label;
        }
    }
}