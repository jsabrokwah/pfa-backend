package com.personal_finance.personal_finance.exception.transaction;

public class ForbiddenActionException extends RuntimeException {
    public ForbiddenActionException(String message) {
        super(message);
    }
}
