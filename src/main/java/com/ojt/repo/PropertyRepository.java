package com.ojt.repo;

import com.ojt.enums.PropertyApprovalStatus;
import com.ojt.model.Property;
import com.ojt.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyRepository extends JpaRepository<Property, Long> {

    long countByApprovalStatus(PropertyApprovalStatus approvalStatus);

    long countBySeller(User seller);

    List<Property> findByApprovalStatusOrderByCreatedAtAsc(PropertyApprovalStatus approvalStatus);

    List<Property> findByApprovalStatusOrderByCreatedAtDesc(PropertyApprovalStatus approvalStatus);

    List<Property> findAllByOrderByCreatedAtDesc();

    List<Property> findBySellerOrderByCreatedAtDesc(User seller);

    List<Property> findTop5BySeller_UserIdOrderByPropertyIdDesc(Long userId);

    long countBySeller_UserIdAndApprovalStatus(Long userId, PropertyApprovalStatus approvalStatus);

    List<Property> findByPropertyId(Long propertyId);

    // List<Property> findByUserId(long UserId);
}
