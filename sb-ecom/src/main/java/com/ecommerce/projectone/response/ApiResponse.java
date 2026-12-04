package com.ecommerce.projectone.response;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        T data,
        ApiError error,
        PaginationMeta pagination,
        Meta meta
) {
    public static <T> ApiResponse<T> success(T data, PaginationMeta pagination, Meta meta) {
        return new ApiResponse<>(true, data, null, pagination, meta);
    }

    public static <T> ApiResponse<T> success(T data, Meta meta) {
        return new ApiResponse<>(true, data, null, null, meta);
    }

    public static <T> ApiResponse<T> error(ApiError error, Meta meta) {
        return new ApiResponse<>(false, null, error, null, meta);
    }
}
