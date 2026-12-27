package com.ojt.repo;

import com.ojt.model.PropertyFeatureMapping;
import com.ojt.model.PropertyFeatureMapping.PropertyFeatureMappingId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyFeatureMappingRepository
        extends JpaRepository<PropertyFeatureMapping, PropertyFeatureMappingId> {
}
