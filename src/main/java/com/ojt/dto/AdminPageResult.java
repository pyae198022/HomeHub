package com.ojt.dto;

import java.util.ArrayList;
import java.util.List;

public record AdminPageResult<T>(
        List<T> items,
        int page,
        int size,
        long totalElements,
        int totalPages) {

    public boolean hasPrevious() {
        return page > 0;
    }

    public boolean hasNext() {
        return page + 1 < totalPages;
    }

    public int firstItemNumber() {
        return totalElements == 0 ? 0 : page * size + 1;
    }

    public int lastItemNumber() {
        return Math.min((page + 1) * size, (int) totalElements);
    }

    public List<Integer> pageNumbers() {
        List<Integer> numbers = new ArrayList<>();
        if (totalPages <= 0) {
            return numbers;
        }
        int maxVisible = 7;
        int start = Math.max(0, Math.min(page - maxVisible / 2, totalPages - maxVisible));
        int end = Math.min(totalPages, start + maxVisible);
        for (int i = start; i < end; i++) {
            numbers.add(i);
        }
        return numbers;
    }
}
