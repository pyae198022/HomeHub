package com.ojt.repo;

import com.ojt.enums.PropertyApprovalStatus;
import com.ojt.model.Property;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.ojt.model.User;

public interface PropertyRepository extends JpaRepository<Property, Long> {

    long countByApprovalStatus(PropertyApprovalStatus approvalStatus);

    List<Property> findByApprovalStatusOrderByCreatedAtAsc(PropertyApprovalStatus approvalStatus);

    List<Property> findAllByOrderByCreatedAtDesc();

    List<Property> findByApprovalStatusOrderByCreatedAtDesc(PropertyApprovalStatus approvalStatus);

        // ---- Seller: My listings ----

    // All properties of one seller, newest first
    List<Property> findBySellerOrderByCreatedAtDesc(User seller);

    // How many properties this seller has
    long countBySeller(User seller);

    // How many RENT (or SALE) properties this seller has
    long countBySellerAndListingType(User seller, String listingType);
}
