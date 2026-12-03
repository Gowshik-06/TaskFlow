package com.dayflow.common.api;

/**
 * Standard success envelope for DayFlow REST responses.
 *
 * <pre>
 * {
 *   "success": true,
 *   "message": "Request completed successfully",
 *   "data": { }
 * }
 * </pre>
 */
public record ApiResponse<T>(boolean success, String message, T data) {

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    public static <T> ApiResponse<T> success(T data) {
        return success("Request completed successfully", data);
    }
}
