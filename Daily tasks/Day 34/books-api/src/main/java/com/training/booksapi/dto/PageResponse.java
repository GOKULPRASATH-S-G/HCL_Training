package com.training.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * One page of results. Returned instead of a bare array, so the client knows how many pages there are.
 */
@Schema(description = "One page of results")
public record PageResponse<T>(
        @Schema(description = "Items on this page") List<T> content,
        @Schema(description = "Zero-based page number", example = "0") int page,
        @Schema(description = "Page size used", example = "20") int size,
        @Schema(description = "Total matching items across all pages", example = "3") long totalElements,
        @Schema(description = "Total number of pages", example = "1") int totalPages,
        @Schema(description = "True on the last page", example = "true") boolean last) {

    public static <T> PageResponse<T> of(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.isLast());
    }
}
