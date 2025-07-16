package com.personal_finance.personal_finance.validation;

import com.personal_finance.personal_finance.dto.transaction.request.TransactionCreationRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RecurringTransactionValidator implements ConstraintValidator<RecurringTransactionConstraint, TransactionCreationRequest> {

    @Override
    public void initialize(RecurringTransactionConstraint constraintAnnotation) {

    }

    @Override
    public boolean isValid(TransactionCreationRequest request, ConstraintValidatorContext context) {
        if (request == null) {
            return true;
        }

        if (Boolean.FALSE.equals(request.isRecurring()) || request.isRecurring() == null) {
            boolean isValidNonRecurring = true;

            if (request.frequency() != null) {
                isValidNonRecurring = false;
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("Frequency must be null for non-recurring transactions.")
                        .addPropertyNode("frequency")
                        .addConstraintViolation();
            }

            if (request.endDate() != null) {
                isValidNonRecurring = false;
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("End date must be null for non-recurring transactions.")
                        .addPropertyNode("endDate")
                        .addConstraintViolation();
            }
            return isValidNonRecurring;
        }

        boolean isValidRecurring = true;

        if (request.frequency() == null) {
            isValidRecurring = false;
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Frequency is required for recurring transactions.")
                    .addPropertyNode("frequency")
                    .addConstraintViolation();
        }

        if (request.endDate() == null) {
            isValidRecurring = false;
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("End date is required for recurring transactions.")
                    .addPropertyNode("endDate")
                    .addConstraintViolation();
        }

        if (request.endDate() != null && request.transactionDate() != null &&
                request.endDate().isBefore(request.transactionDate())) {
            isValidRecurring = false;
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("End date must be on or after the transaction date for recurring transactions.")
                    .addPropertyNode("endDate")
                    .addConstraintViolation();
        }

        return isValidRecurring;
    }
}