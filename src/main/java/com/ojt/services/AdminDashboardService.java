package com.ojt.services;

import com.ojt.dto.AdminDashboardSummary;
import com.ojt.dto.AdminPropertiesView;
import com.ojt.dto.AdminPropertyDetail;
import com.ojt.dto.AdminReportsView;
import com.ojt.dto.AdminUserDetail;
import com.ojt.dto.AdminUsersView;
import com.ojt.enums.UserStatus;

public interface AdminDashboardService {

    AdminDashboardSummary getDashboardSummary();

    AdminPropertiesView getPropertiesView(String statusFilter, String query);

    AdminPropertyDetail getPropertyDetail(Long propertyId);

    AdminUsersView getUsersView(String filter, String query, Long currentAdminId);

    AdminUserDetail getUserDetail(Long userId);

    AdminReportsView getReportsView(String statusFilter);

    void dismissReportsForProperty(Long propertyId, Long adminId);

    void removeReportedProperty(Long propertyId, Long adminId, String adminNote);

    void approveProperty(Long propertyId);

    void approveProperty(Long propertyId, Long adminId);

    void rejectProperty(Long propertyId);

    void rejectProperty(Long propertyId, Long adminId, String reason);

    void updateUserStatus(Long userId, Long currentAdminId, UserStatus newStatus);

    void updateUserStatus(Long userId, Long currentAdminId, UserStatus newStatus, String reason);
}
