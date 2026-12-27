package com.ojt.dto;

public record AdminReviewItem(
        Long reviewId,
        String decision,
        String adminName,
        String reason,
        String reviewedLabel) {
}
