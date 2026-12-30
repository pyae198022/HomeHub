package com.ojt.repo;

import com.ojt.model.RentalApplication;
import com.ojt.model.User;
import java.util.List;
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

    @Query("""
            select r
            from RentalApplication r
            join fetch r.buyer
            join fetch r.property
            where r.property.seller.userId = :sellerId
              and r.status in :statuses
            order by r.createdAt desc
            """)
    List<RentalApplication> findBySellerAndStatusesOrderByCreatedAtDesc(
            @Param("sellerId") Long sellerId,
            @Param("statuses") List<RentalApplicationStatus> statuses);
}
