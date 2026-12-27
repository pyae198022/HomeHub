package com.ojt.repo;

import com.ojt.model.Property;
import com.ojt.model.PropertyReview;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyReviewRepository extends JpaRepository<PropertyReview, Long> {

    List<PropertyReview> findByPropertyOrderByReviewedAtDesc(Property property);

    Optional<PropertyReview> findTopByPropertyOrderByReviewedAtDesc(Property property);
}
