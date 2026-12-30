package com.ojt.dto;

import java.util.List;

public record AdminReportsView(
        long openCount,
        long resolvedCount,
        long pendingBadge,
        String activeFilter,
        List<AdminReportRow> rows) {
}
