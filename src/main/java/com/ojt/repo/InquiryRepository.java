package com.ojt.repo;

import com.ojt.enums.InquiryStatus;
import com.ojt.model.Inquiry;
import com.ojt.model.User;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

    long countByBuyer(User buyer);

    long countByPropertySellerUserId(Long sellerId);

    long countByPropertySellerUserIdAndStatus(Long sellerId, InquiryStatus status);

      @Query("""
        SELECT i
        FROM Inquiry i
        JOIN FETCH i.buyer
        JOIN FETCH i.property
        WHERE i.property.seller.userId = :sellerId
        AND i.status = :status
        ORDER BY i.createdAt DESC
        """)
    List<Inquiry> findBySellerIdAndStatusOrderByCreatedAtDesc(
            @Param("sellerId") Long sellerId,
            @Param("status") InquiryStatus status);

@Query("""
        SELECT i
        FROM Inquiry i
        JOIN FETCH i.buyer
        JOIN FETCH i.property
        WHERE i.property.seller.userId = :sellerId
        ORDER BY i.createdAt DESC
        """)
    List<Inquiry> findBySellerIdOrderByCreatedAtDesc(
            @Param("sellerId") Long sellerId);

    @Query("""
        SELECT i
        FROM Inquiry i
        JOIN FETCH i.buyer
        JOIN FETCH i.property
        WHERE i.inquiryId = :id
        AND i.property.seller.userId = :sellerId
        """)
    Optional<Inquiry> getInquiryDetailsById(
            @Param("id") Long id,
            @Param("sellerId") Long sellerId);
}
