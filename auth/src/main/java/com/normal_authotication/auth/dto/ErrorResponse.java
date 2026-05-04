package com.normal_authotication.auth.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(

        int status,
        String error,
        String message,
        String path,
        LocalDateTime timestamp,
        Map<String, String> validationErrors    // field → error message (null if not a validation error)

) {
    // Overloaded constructor for simple errors (no validation errors)
    public ErrorResponse(int status, String error, String message, String path) {
        this(status, error, message, path, LocalDateTime.now(), null);
    }
}