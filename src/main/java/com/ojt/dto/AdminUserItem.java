package com.ojt.dto;

public record AdminUserItem(
        Long userId,
        String fullName,
        String email,
        String phone,
        String role,
        String status,
        String joinedLabel,
        String initials) {
}
