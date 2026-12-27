package com.ojt.dto;

import java.util.List;

public record AdminUserDetail(
        Long userId,
        String fullName,
        String email,
        String phone,
        String role,
        String status,
        String initials,
        String joinedLabel,
        String updatedLabel,
        long propertyCount,
        List<AdminPropertyItem> properties,
        List<AdminStatusHistoryItem> statusHistory) {
}
