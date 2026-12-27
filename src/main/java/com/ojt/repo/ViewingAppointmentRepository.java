package com.ojt.repo;

import com.ojt.model.ViewingAppointment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ViewingAppointmentRepository extends JpaRepository<ViewingAppointment, Long> {
}
