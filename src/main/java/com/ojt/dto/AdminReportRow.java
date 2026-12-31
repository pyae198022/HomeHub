package com.ojt.dto;

public record AdminReportRow(
        Long propertyId,
        String propertyTitle,
        String sellerName,
        String reasonLabel,
        String descriptionQuote,
        long reportCount,
        String reporterPrimary,
        String reporterExtra,
        String latestLabel,
        String resolutionLabel,
        String resolutionKey,
        boolean open,
        String thumbType) {
}
