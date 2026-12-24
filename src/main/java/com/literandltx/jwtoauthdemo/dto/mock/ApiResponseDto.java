package com.literandltx.jwtoauthdemo.dto.mock;

public record ApiResponseDto<T>(
        String status,
        T data,
        ApiError error
) {
    public static <T> ApiResponseDto<T> success(T data) {
        return new ApiResponseDto<>("success", data, null);
    }

    public static <T> ApiResponseDto<T> error(String code, String message) {
        return new ApiResponseDto<>("error", null, new ApiError(code, message));
    }

    public record ApiError(
            String code,
            String message
    ) {}
}
