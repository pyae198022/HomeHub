package com.ojt.repo;

import com.ojt.model.PropertyReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyReportRepository extends JpaRepository<PropertyReport, Long> {
    long count();
}
