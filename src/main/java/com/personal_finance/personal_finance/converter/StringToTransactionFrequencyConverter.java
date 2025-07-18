package com.personal_finance.personal_finance.converter;

import com.personal_finance.personal_finance.enums.transaction.TransactionFrequency;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class StringToTransactionFrequencyConverter implements Converter<String, TransactionFrequency> {

    @Override
    public TransactionFrequency convert(String source) {
        try {
            return TransactionFrequency.valueOf(source.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid transaction frequency: " + source);
        }
    }
}
