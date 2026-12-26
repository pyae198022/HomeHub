package com.ojt.services;

import java.util.List;

import com.ojt.dto.AdminDashboardSummary;
import com.ojt.dto.AdminPropertyItem;
import com.ojt.dto.AdminUserItem;
import com.ojt.enums.PropertyApprovalStatus;
import com.ojt.enums.UserRole;

public interface AdminDashboardService {

    AdminDashboardSummary getDashboardSummary();

    List<AdminPropertyItem> getAllProperties(PropertyApprovalStatus status);

    List<AdminUserItem> getAllUsers(UserRole role);

    void approveProperty(Long propertyId);

    void rejectProperty(Long propertyId);
}
