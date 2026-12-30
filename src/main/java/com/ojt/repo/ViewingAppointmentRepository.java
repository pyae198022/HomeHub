package com.ojt.repo;

import com.ojt.enums.ViewingAppointmentStatus;
import com.ojt.model.ViewingAppointment;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ViewingAppointmentRepository extends JpaRepository<ViewingAppointment, Long> {

    long countByProperty_Seller_UserIdAndAppointmentDateGreaterThanEqualAndAppointmentDateLessThan(
            Long sellerId, LocalDate startDate, LocalDate endDate);

    long countByProperty_Seller_UserIdAndStatus(
            Long sellerId, ViewingAppointmentStatus status);

    @Query("""
            select v
            from ViewingAppointment v
            join fetch v.buyer
            join fetch v.property
            where v.property.seller.userId = :sellerId
              and v.status = :status
            order by v.createdAt desc
            """)
    List<ViewingAppointment> findBySellerAndStatusOrderByCreatedAtDesc(
            @Param("sellerId") Long sellerId,
            @Param("status") ViewingAppointmentStatus status);
}
