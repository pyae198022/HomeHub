package com.ojt.dto;

public record AdminPropertyItem(
        Long propertyId,
        String title,
        String metaLine,
        String sellerLine,
        String approvalStatus,
        String createdLabel,
        String thumbType) {
}
