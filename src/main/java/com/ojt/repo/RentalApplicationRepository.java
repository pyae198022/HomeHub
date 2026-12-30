package com.ojt.repo;

import com.ojt.model.RentalApplication;
import com.ojt.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ojt.enums.RentalApplicationStatus;

public interface RentalApplicationRepository extends JpaRepository<RentalApplication, Long> {

    long countByBuyer(User buyer);

    long countByProperty_Seller_UserId(Long sellerId);

    @Query("""
            select count(r)
            from RentalApplication r
            where r.property.seller.userId = :sellerId
              and r.status in :statuses
            """)
    long countBySellerAndStatuses(
            @Param("sellerId") Long sellerId,
            @Param("statuses") Iterable<RentalApplicationStatus> statuses);
}
