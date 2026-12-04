package com.ecommerce.projectone.response;

public record PaginationMeta(int page, int size, long totalElements, int totalPages) {
}
