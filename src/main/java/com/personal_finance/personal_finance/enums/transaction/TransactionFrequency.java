package com.personal_finance.personal_finance.enums.transaction;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum TransactionFrequency {
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY;

    @JsonCreator
    public static TransactionFrequency fromValue(String value) {
        for (TransactionFrequency frequency : values()) {
            if (frequency.name().equalsIgnoreCase(value)) {
                return frequency;
            }
        }
        throw new IllegalArgumentException("Invalid frequency: " + value);
    }
}
