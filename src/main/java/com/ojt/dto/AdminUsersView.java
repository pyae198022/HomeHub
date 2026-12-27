package com.ojt.dto;

import java.util.List;

public record AdminUsersView(
        long allCount,
        long sellerCount,
        long buyerCount,
        long suspendedCount,
        long pendingCount,
        long openReportCount,
        String activeFilter,
        String query,
        List<AdminUserRow> rows) {
}
