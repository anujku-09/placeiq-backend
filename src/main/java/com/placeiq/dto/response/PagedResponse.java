package com.placeiq.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Stable pagination envelope that decouples API contracts from Spring Data's internal
 * {@link Page} serialization structure.
 */
public record PagedResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last
) {
    public static <T> PagedResponse<T> from(Page<T> pageData) {
        return new PagedResponse<>(
                pageData.getContent(),
                pageData.getNumber(),
                pageData.getSize(),
                pageData.getTotalElements(),
                pageData.getTotalPages(),
                pageData.isLast()
        );
    }
}
