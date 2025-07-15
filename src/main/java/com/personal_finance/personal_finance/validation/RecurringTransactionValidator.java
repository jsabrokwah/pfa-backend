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
        if (request.isRecurring() != null && !request.isRecurring()) {
            return true;
        }

        boolean isValid = true;
        if (request.frequency() == null) {
            isValid = false;

            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Frequency is required for recurring transactions.")
                    .addPropertyNode("transactionFrequency")
                    .addConstraintViolation();
        }

        if (request.endDate() == null) {
            isValid = false;
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("End date is required for recurring transactions.")
                    .addPropertyNode("endDate")
                    .addConstraintViolation();
        }


        if (request.isRecurring() && request.endDate() != null && request.transactionDate() != null &&
                request.endDate().isBefore(request.transactionDate())) {
            isValid = false;
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("End date must be on or after the transaction date for recurring transactions.")
                    .addPropertyNode("endDate")
                    .addConstraintViolation();
        }


        return isValid;
    }
}