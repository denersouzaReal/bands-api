package com.radiofm.band_api.dto;


import java.util.List;

public record PagedResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {

    public static <T> PagedResponse<T> of(List<T> allItems, int page, int size) {
        int totalElements = allItems.size();
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 1;
        int safePage = Math.min(page, totalPages > 0 ? totalPages - 1 : 0);

        int fromIndex = safePage * size;
        int toIndex = Math.min(fromIndex + size, totalElements);

        List<T> pageContent = fromIndex >= totalElements
                ? List.of()
                : allItems.subList(fromIndex, toIndex);

        return new PagedResponse<>(
                pageContent,
                safePage,
                size,
                totalElements,
                totalPages,
                safePage == 0,
                safePage >= totalPages - 1
        );
    }
}
