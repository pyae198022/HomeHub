package com.ojt.dto;

import java.util.List;

public record AdminDashboardSummary(
        long liveProperties,
        long totalProperties,
        long pendingCount,
        long totalUsers,
        long sellerCount,
        long buyerCount,
        long adminCount,
        long openReportCount,
        String oldestReportLabel,
        long suspendedUsers,
        long deactivatedUsers,
        List<PendingPropertyItem> pendingItems,
        List<ReportedPropertyItem> reportedItems) {
}
