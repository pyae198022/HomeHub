package com.ojt.services;

import java.util.List;
import java.util.Optional;

import com.ojt.enums.InquiryStatus;
import com.ojt.model.Inquiry;
import com.ojt.model.Property;
import com.ojt.model.User;

public interface PropertiesService {

    List<Property> getLatestProperties(Long userId);

    long countApprovedProperties(Long userId);

    long countPendingProperties(Long userId);

    long countInquiries(Long sellerId);

    long countWaitingInquiries(Long sellerId);

    long countRepliedInquiries(Long sellerId);

    List<Inquiry> getInquiries(Long sellerId);

    List<Inquiry> getStatusInquiries(Long sellerId ,InquiryStatus status);

    long countViewingsThisWeek(Long sellerId);

    long countViewingsStatus(Long sellerId);

    List<Property> findPropertyById(long id);

    List<User> findByid(long id);

    Optional<Inquiry> getInquiryDetails(Long id, Long sellerId);

    // List<Property> findByUserId(int userId);
}
