package com.ojt.repo;

import com.ojt.enums.UserRole;
import com.ojt.enums.UserStatus;
import com.ojt.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndUserIdNot(String email, Long userId);

    long countByRole(UserRole role);

    long countByStatus(UserStatus status);

    List<User> findAllByOrderByCreatedAtDesc();

    List<User> findByRoleOrderByCreatedAtDesc(UserRole role);
}
