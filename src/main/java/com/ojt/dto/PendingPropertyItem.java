package com.ojt.dto;

public record PendingPropertyItem(
        Long propertyId,
        String title,
        String metaLine,
        String submittedLine,
        String thumbType) {
}
