package com.ojt.repo;

import com.ojt.model.RentalApplication;
import com.ojt.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalApplicationRepository extends JpaRepository<RentalApplication, Long> {

    long countByBuyer(User buyer);
}
