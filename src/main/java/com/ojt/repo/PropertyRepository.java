package com.ojt.repo;

import com.ojt.enums.PropertyApprovalStatus;
import com.ojt.model.Property;
import com.ojt.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyRepository extends JpaRepository<Property, Long> {

    // ---- Admin ----
    long countByApprovalStatus(PropertyApprovalStatus approvalStatus);

    List<Property> findByApprovalStatusOrderByCreatedAtAsc(PropertyApprovalStatus approvalStatus);

    List<Property> findByApprovalStatusOrderByCreatedAtDesc(PropertyApprovalStatus approvalStatus);

    List<Property> findAllByOrderByCreatedAtDesc();

    // ---- Seller: My listings ----

    // All properties of one seller, newest first
    List<Property> findBySellerOrderByCreatedAtDesc(User seller);

    // How many properties this seller has
    long countBySeller(User seller);

    // How many RENT (or SALE) properties this seller has
    long countBySellerAndListingType(User seller, String listingType);

    // One property, but only if it belongs to this seller
    Optional<Property> findByPropertyIdAndSeller(Long propertyId, User seller);
}