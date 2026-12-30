package com.ojt.services;

import java.util.List;

import com.ojt.model.Property;
import com.ojt.model.User;

public interface PropertiesService {

    List<Property> getLatestProperties(Long userId);

    long countApprovedProperties(Long userId);

    long countPendingProperties(Long userId);

    long countInquiries(Long sellerId);

    long countWaitingInquiries(Long sellerId);

    long countViewingsThisWeek(Long sellerId);

    long countViewingsStatus(Long sellerId);

    List<Property> findPropertyById(long id);

    List<User> findByid(long id);

    // List<Property> findByUserId(int userId);
}
