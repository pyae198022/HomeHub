package com.ojt.dto;

public record AdminUserRow(
        Long userId,
        String initials,
        String fullName,
        String email,
        boolean self,
        String roleLabel,
        String roleKey,
        String statusLabel,
        String statusKey,
        String activityText,
        boolean active,
        boolean suspended,
        boolean deactivated) {
}
