package com.personal_finance.personal_finance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {
    private int status;
    private String error;
    private String message;
    private LocalDateTime timestamp;
    private String path;
    private Map<String, String> errors;

    public ErrorResponse(int value, String reasonPhrase, String message, LocalDateTime now, String requestURI) {
        this.status = value;
        this.error = reasonPhrase;
        this.message = message;
        this.timestamp = now;
        this.path = requestURI;
    }
}