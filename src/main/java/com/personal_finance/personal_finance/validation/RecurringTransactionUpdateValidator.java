package com.personal_finance.personal_finance.validation;

import com.personal_finance.personal_finance.dto.transaction.request.TransactionUpdateRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class RecurringTransactionUpdateValidator implements ConstraintValidator<RecurringTransactionConstraint, TransactionUpdateRequest> {

    @Override
    public void initialize(RecurringTransactionConstraint constraintAnnotation) {

    }

    @Override
    public boolean isValid(TransactionUpdateRequest request, ConstraintValidatorContext context) {
        if (request.isRecurring() == null) {
            return true;
        }

        if (!request.isRecurring()) {
            if (request.endDate() != null || request.frequency() != null) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("End date and frequency must be null for non-recurring transactions.")
                        .addConstraintViolation();
                return false;
            }
            return true;
        }


        boolean isValid = true;

        if (request.frequency() == null) {
            isValid = false;
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Frequency is required for recurring transactions.")
                    .addPropertyNode("frequency")
                    .addConstraintViolation();
        }

        if (request.endDate() == null) {
            isValid = false;
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("End date is required for recurring transactions.")
                    .addPropertyNode("endDate")
                    .addConstraintViolation();
        }


        if (request.endDate() != null && request.transactionDate() != null && request.endDate().isBefore(request.transactionDate())) {
            isValid = false;
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("End date must be on or after the transaction date for recurring transactions.")
                    .addPropertyNode("endDate")
                    .addConstraintViolation();
        }

        return isValid;
    }
}