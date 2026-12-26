package com.ojt.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ojt.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    long count();

    Optional<User> findByEmailIgnoreCase(String email);
}
