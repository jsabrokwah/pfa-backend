package com.personal_finance.personal_finance.validation;


import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = {
        RecurringTransactionValidator.class,
        RecurringTransactionUpdateValidator.class
})
@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RecurringTransactionConstraint {
    String message() default "Frequency and End Date are required for recurring transactions.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}