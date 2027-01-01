package com.ojt.servicesimpl;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.ojt.enums.InquiryStatus;
import com.ojt.enums.PropertyApprovalStatus;
import com.ojt.enums.ViewingAppointmentStatus;
import com.ojt.model.Inquiry;
import com.ojt.model.Property;
import com.ojt.model.User;
import com.ojt.repo.InquiryRepository;
import com.ojt.repo.PropertyRepository;
import com.ojt.repo.UserRepository;
import com.ojt.repo.ViewingAppointmentRepository;
import com.ojt.services.PropertiesService;

@Service
public class PropertiesServiceimp implements PropertiesService {

    private final PropertyRepository propertyRepository;
    private final InquiryRepository inquiryRepository;
    private final ViewingAppointmentRepository viewingAppointmentRepository;
    private final UserRepository userRepository;

    public PropertiesServiceimp(PropertyRepository propertyRepository
                                ,InquiryRepository inquiryRepository
                                ,ViewingAppointmentRepository viewingAppointmentRepository
                                ,UserRepository userRepository
    ) {
        this.propertyRepository = propertyRepository;
        this.inquiryRepository = inquiryRepository;
        this.viewingAppointmentRepository = viewingAppointmentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<Property> getLatestProperties(Long userId) {
        return propertyRepository.findTop5BySeller_UserIdOrderByPropertyIdDesc(userId);
    }

    @Override
    public List<Property> findPropertyById(long id) {
        return propertyRepository.findByPropertyId(id);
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
    public Optional<Inquiry> getInquiryDetails(Long id, Long sellerId) {
        return inquiryRepository.getInquiryDetailsById(id, sellerId);
    }

    @Override
    public long countWaitingInquiries(Long sellerId) {
        return inquiryRepository.countByPropertySellerUserIdAndStatus(
            sellerId, InquiryStatus.WAITING);
    }

    @Override
    public long countRepliedInquiries(Long sellerId) {
        return inquiryRepository.countByPropertySellerUserIdAndStatus(
            sellerId, InquiryStatus.REPLIED);
    }

    @Override
    public List<Inquiry> getInquiries(Long sellerId) {
        return inquiryRepository.findBySellerIdOrderByCreatedAtDesc(
                sellerId);
    }

    @Override
    public List<Inquiry> getStatusInquiries(Long sellerId ,InquiryStatus status) {
        return inquiryRepository.findBySellerIdAndStatusOrderByCreatedAtDesc(
                sellerId, status);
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
    public List<User> findByid(long id) {
        return userRepository.findByUserId(id);
    }

    // @Override
    // public List<Property> findByUserId(int userId) {
    //     return propertyRepository.findByUserId(userId);
    // }
}
