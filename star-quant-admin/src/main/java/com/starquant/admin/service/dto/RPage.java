package com.starquant.admin.service.dto;

import java.util.List;

public record RPage<T>(List<T> content, long total, int pages) {

    public static <T> RPage<T> paginate(List<T> list, int page, int pageSize) {
        if (page <= 0) page = 1;
        if (pageSize <= 0) pageSize = 10;

        int total = list.size();
        int pages = (int) Math.ceil((double) total / pageSize);

        int fromIndex = (page - 1) * pageSize;
        if (fromIndex >= total) {
            return new RPage<>(List.of(), total, pages);
        }

        int toIndex = Math.min(fromIndex + pageSize, total);
        List<T> pageData = list.subList(fromIndex, toIndex);
        return new RPage<>(pageData, total, pages);
    }
}
