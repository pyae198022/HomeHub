package com.ojt.repo;

import com.ojt.enums.PropertyReportStatus;
import com.ojt.model.PropertyReport;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyReportRepository extends JpaRepository<PropertyReport, Long> {

    long countByStatus(PropertyReportStatus status);

    List<PropertyReport> findByStatusOrderByCreatedAtAsc(PropertyReportStatus status);
}
