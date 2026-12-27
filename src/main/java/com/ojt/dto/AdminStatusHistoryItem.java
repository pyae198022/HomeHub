package com.ojt.dto;

public record AdminStatusHistoryItem(
        Long historyId,
        String previousStatus,
        String newStatus,
        String reason,
        String adminName,
        String createdLabel) {
}
