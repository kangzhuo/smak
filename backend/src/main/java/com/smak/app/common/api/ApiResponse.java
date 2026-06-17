package com.smak.app.common.api;

public record ApiResponse<T>(String code, String message, T data) {
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(ErrorCode.OK.name(), "success", data);
    }

    public static ApiResponse<Object> failure(ErrorCode code, String message) {
        return new ApiResponse<>(code.name(), message, null);
    }
}