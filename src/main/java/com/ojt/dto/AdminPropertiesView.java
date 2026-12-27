package com.ojt.dto;

import java.util.List;

public record AdminPropertiesView(
        long allCount,
        long pendingCount,
        long approvedCount,
        long rejectedCount,
        long openReportCount,
        String activeFilter,
        String query,
        List<AdminPropertyRow> rows) {
}
