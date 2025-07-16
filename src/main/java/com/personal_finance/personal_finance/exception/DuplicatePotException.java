package com.personal_finance.personal_finance.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT) // 409 Conflict
public class DuplicatePotException extends RuntimeException {

    public DuplicatePotException(String message) {
        super(message);
    }

    public DuplicatePotException(String message, Throwable cause) {
        super(message, cause);
    }
}