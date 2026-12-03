package com.dayflow.common.api;

import java.time.Instant;
import java.util.Map;

/**
 * Standard error envelope for DayFlow REST responses.
 */
public record ApiErrorResponse(
        boolean success,
        String message,
        Map<String, String> errors,
        Instant timestamp,
        String path
) {

    public static ApiErrorResponse of(String message, Map<String, String> errors, String path) {
        return new ApiErrorResponse(false, message, errors, Instant.now(), path);
    }
}
