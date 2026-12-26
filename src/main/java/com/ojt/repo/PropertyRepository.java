package com.ojt.repo;

import com.ojt.enums.PropertyApprovalStatus;
import com.ojt.model.Property;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyRepository extends JpaRepository<Property, Long> {

    long countByApprovalStatus(PropertyApprovalStatus approvalStatus);

    List<Property> findByApprovalStatusOrderByCreatedAtAsc(PropertyApprovalStatus approvalStatus);

    List<Property> findAllByOrderByCreatedAtDesc();

    List<Property> findByApprovalStatusOrderByCreatedAtDesc(PropertyApprovalStatus approvalStatus);
}
