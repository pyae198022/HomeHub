package com.ojt.dto;

public record ReportedPropertyItem(
        Long reportId,
        Long propertyId,
        String propertyTitle,
        long reportCount,
        String detailLine) {
}
