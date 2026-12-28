package com.petportal.service;

import com.petportal.common.exception.InvalidRequestException;
import com.petportal.dto.PageResponse;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/** Shared pagination normalization and sort-property whitelist enforcement. */
final class PaginationSupport {

    private PaginationSupport() {
    }

    static Pageable normalize(Pageable pageable, List<String> allowedSortProperties, Sort defaultSort) {
        if (pageable == null || pageable.isUnpaged()) {
            return PageRequest.of(PageResponse.DEFAULT_PAGE_NUMBER, PageResponse.DEFAULT_PAGE_SIZE, defaultSort);
        }

        int page = Math.max(PageResponse.DEFAULT_PAGE_NUMBER, pageable.getPageNumber());
        int requestedSize = pageable.getPageSize();
        int size = requestedSize <= 0
                ? PageResponse.DEFAULT_PAGE_SIZE
                : Math.min(requestedSize, PageResponse.MAX_PAGE_SIZE);

        Sort validatedSort = validateSort(pageable.getSort(), allowedSortProperties, defaultSort);
        return PageRequest.of(page, size, validatedSort);
    }

    private static Sort validateSort(Sort sort, List<String> allowedSortProperties, Sort defaultSort) {
        if (sort == null || sort.isUnsorted()) {
            return defaultSort;
        }
        for (Sort.Order order : sort) {
            if (!allowedSortProperties.contains(order.getProperty())) {
                throw new InvalidRequestException(
                        "Unsupported sort property '" + order.getProperty()
                                + "'. Allowed sort properties: " + String.join(", ", allowedSortProperties) + ".");
            }
        }
        return sort;
    }
}
