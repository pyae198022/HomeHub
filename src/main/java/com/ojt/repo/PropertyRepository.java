package com.ojt.repo;

// import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
// import org.springframework.data.jpa.repository.Query;
// import org.springframework.data.repository.query.Param;

import com.ojt.model.Property;

public interface PropertyRepository extends JpaRepository<Property, Long> {
    long count();

    // @Query("SELECT p FROM properties p LEFT JOIN users u WHERE p.user_id = u.id")
    // Optional<Property> currentUserProperty(@Param("userId")int userId);

}
