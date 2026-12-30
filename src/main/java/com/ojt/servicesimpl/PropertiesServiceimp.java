package com.ojt.servicesimpl;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ojt.enums.InquiryStatus;
import com.ojt.enums.PropertyApprovalStatus;
import com.ojt.enums.RentalApplicationStatus;
import com.ojt.enums.ViewingAppointmentStatus;
import com.ojt.model.Inquiry;
import com.ojt.model.Property;
import com.ojt.model.RentalApplication;
import com.ojt.model.ViewingAppointment;
import com.ojt.repo.InquiryRepository;
import com.ojt.repo.PropertyRepository;
import com.ojt.repo.RentalApplicationRepository;
import com.ojt.repo.ViewingAppointmentRepository;
import com.ojt.services.PropertiesService;
// import java.util.List;

@Service
public class PropertiesServiceimp implements PropertiesService {

    private final PropertyRepository propertyRepository;
    private final InquiryRepository inquiryRepository;
    private final ViewingAppointmentRepository viewingAppointmentRepository;
    private final RentalApplicationRepository rentalApplicationRepository;

    public PropertiesServiceimp(PropertyRepository propertyRepository
                                ,InquiryRepository inquiryRepository
                                ,ViewingAppointmentRepository viewingAppointmentRepository
                                ,RentalApplicationRepository rentalApplicationRepository
    ) {
        this.propertyRepository = propertyRepository;
        this.inquiryRepository = inquiryRepository;
        this.viewingAppointmentRepository = viewingAppointmentRepository;
        this.rentalApplicationRepository = rentalApplicationRepository;
    }

    @Override
    public List<Property> getLatestProperties(Long userId) {
        return propertyRepository.findTop5BySeller_UserIdOrderByPropertyIdDesc(userId);
    }

    @Override
    public long countApprovedProperties(Long userId) {
        return propertyRepository.countBySeller_UserIdAndApprovalStatus(
                userId, PropertyApprovalStatus.APPROVED);
    }

    @Override
    public long countPendingProperties(Long userId) {
        return propertyRepository.countBySeller_UserIdAndApprovalStatus(
                userId, PropertyApprovalStatus.PENDING);
    }

    @Override
    public long countInquiries(Long sellerId) {
        return inquiryRepository.countByPropertySellerUserId(sellerId);
    }

    @Override
    public long countWaitingInquiries(Long sellerId) {
        return inquiryRepository.countByPropertySellerUserIdAndStatus(
            sellerId, InquiryStatus.WAITING);
    }

    @Override
    public List<Inquiry> getWaitingInquiries(Long sellerId) {
        return inquiryRepository.findBySellerIdAndStatusOrderByCreatedAtDesc(
                sellerId, InquiryStatus.WAITING);
    }

    @Override
    public long countViewingsThisWeek(Long sellerId) {
        LocalDate today = LocalDate.now();
        LocalDate start = today.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        return viewingAppointmentRepository
                .countByProperty_Seller_UserIdAndAppointmentDateGreaterThanEqualAndAppointmentDateLessThan(
                        sellerId, start, start.plusWeeks(1));
    }

    @Override
    public long countViewingsStatus(Long sellerId) {
        return viewingAppointmentRepository.countByProperty_Seller_UserIdAndStatus(
        sellerId, ViewingAppointmentStatus.PENDING);
    }

    @Override
    public List<ViewingAppointment> getPendingViewings(Long sellerId) {
        return viewingAppointmentRepository.findBySellerAndStatusOrderByCreatedAtDesc(
                sellerId, ViewingAppointmentStatus.PENDING);
    }

    @Override
    public long countRentalApplications(Long sellerId) {
        return rentalApplicationRepository.countByProperty_Seller_UserId(sellerId);
    }

    @Override
    public long countPendingRentalApplications(Long sellerId) {
        return rentalApplicationRepository.countBySellerAndStatuses(
                sellerId,
                List.of(RentalApplicationStatus.SUBMITTED, RentalApplicationStatus.UNDER_REVIEW));
    }

    @Override
    public List<RentalApplication> getPendingRentalApplications(Long sellerId) {
        return rentalApplicationRepository.findBySellerAndStatusesOrderByCreatedAtDesc(
                sellerId,
                List.of(RentalApplicationStatus.SUBMITTED, RentalApplicationStatus.UNDER_REVIEW));
    }
}
