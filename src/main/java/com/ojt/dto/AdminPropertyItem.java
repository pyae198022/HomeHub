package com.ojt.dto;

public record AdminPropertyItem(
        Long propertyId,
        String title,
        String metaLine,
        String submittedLine,
        String approvalStatus,
        String submittedDate,
        String thumbType) {
}
