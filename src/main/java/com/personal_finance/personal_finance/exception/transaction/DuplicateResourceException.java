package com.personal_finance.personal_finance.exception.transaction;

public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
