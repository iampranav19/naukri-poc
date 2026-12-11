package org.pranav.naukri.common.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/** One page of results, in the flat shape the UI reads (content, totalPages, totalElements at the top level). */
public record PageResponseDto<T>(
        List<T> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {

    public static <T> PageResponseDto<T> from(Page<T> page) {
        return new PageResponseDto<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.isFirst(), page.isLast());
    }
}
