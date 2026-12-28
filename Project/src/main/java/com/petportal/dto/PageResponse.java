package com.petportal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import org.springframework.data.domain.Page;

/** Stable, explicit pagination envelope decoupled from Spring Data's internal Page serialization. */
@Schema(description = "0-based paginated response envelope")
public record PageResponse<T>(
        @Schema(description = "Items on the current page") List<T> content,
        @Schema(description = "0-based current page index", example = "0") int page,
        @Schema(description = "Requested page size (default 20, max 100)", example = "20") int size,
        @Schema(description = "Total matching items across all pages", example = "42") long totalElements,
        @Schema(description = "Total number of pages", example = "3") int totalPages) {

    public static final int DEFAULT_PAGE_NUMBER = 0;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    public static <T> PageResponse<T> from(Page<T> springPage) {
        return new PageResponse<>(
                springPage.getContent(),
                springPage.getNumber(),
                springPage.getSize(),
                springPage.getTotalElements(),
                springPage.getTotalPages());
    }
}
