package com.ojt.services;

import java.util.List;

import com.ojt.model.Property;

public interface PropertiesService {

    List<Property> getLatestProperties(Long userId);

    long countApprovedProperties(Long userId);

    long countPendingProperties(Long userId);

    long countInquiries(Long sellerId);

    long countWaitingInquiries(Long sellerId);

    long countViewingsThisWeek(Long sellerId);

    long countViewingsStatus(Long sellerId);

    long countRentalApplications(Long sellerId);

    long countPendingRentalApplications(Long sellerId);
}
