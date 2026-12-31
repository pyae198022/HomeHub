package com.ojt.repo;

import com.ojt.enums.PropertyReportStatus;
import com.ojt.model.PropertyReport;
import com.ojt.model.User;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyReportRepository extends JpaRepository<PropertyReport, Long> {

    long countByStatus(PropertyReportStatus status);

    long countByPropertySellerAndStatus(User seller, PropertyReportStatus status);

    List<PropertyReport> findByStatusOrderByCreatedAtAsc(PropertyReportStatus status);

    List<PropertyReport> findByStatusInOrderByCreatedAtDesc(Collection<PropertyReportStatus> statuses);

    List<PropertyReport> findByPropertyPropertyIdAndStatus(Long propertyId, PropertyReportStatus status);
}
