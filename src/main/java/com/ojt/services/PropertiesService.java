package com.ojt.services;

import java.util.List;

import com.ojt.model.Inquiry;
import com.ojt.model.Property;
import com.ojt.model.RentalApplication;
import com.ojt.model.ViewingAppointment;

public interface PropertiesService {

    List<Property> getLatestProperties(Long userId);

    long countApprovedProperties(Long userId);

    long countPendingProperties(Long userId);

    long countInquiries(Long sellerId);

    long countWaitingInquiries(Long sellerId);

    List<Inquiry> getWaitingInquiries(Long sellerId);

    long countViewingsThisWeek(Long sellerId);

    long countViewingsStatus(Long sellerId);

    List<ViewingAppointment> getPendingViewings(Long sellerId);

    long countRentalApplications(Long sellerId);

    long countPendingRentalApplications(Long sellerId);

    List<RentalApplication> getPendingRentalApplications(Long sellerId);
}
