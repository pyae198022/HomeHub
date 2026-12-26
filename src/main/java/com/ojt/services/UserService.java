package com.ojt.services;

import java.util.Optional;

import com.ojt.model.User;

public interface UserService {
    
    Optional<User> findByEmail(String email);

} 
