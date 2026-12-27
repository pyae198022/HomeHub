package com.ojt.repo;

import com.ojt.enums.ViewingAppointmentStatus;
import com.ojt.model.ViewingAppointment;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ViewingAppointmentRepository extends JpaRepository<ViewingAppointment, Long> {

    long countByProperty_Seller_UserIdAndAppointmentDateGreaterThanEqualAndAppointmentDateLessThan(
            Long sellerId, LocalDate startDate, LocalDate endDate);

    long countByProperty_Seller_UserIdAndStatus(
            Long sellerId, ViewingAppointmentStatus status);
}
