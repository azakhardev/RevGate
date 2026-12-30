package cz.zakharchenkoartem.revgate.dto.common;

import java.util.List;

import org.springframework.data.domain.Page;

/** One page of any list; {@code page} starts at 0. */
public record PageResponse<T>(
        List<T> items,
        int page,
        int totalPages,
        long totalEntries) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getTotalPages(), page.getTotalElements());
    }
}
