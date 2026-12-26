package com.ojt.servicesimpl;

import java.util.Optional;

import com.ojt.model.User;
import com.ojt.repo.UserRepository;
import com.ojt.services.UserService;

public class UserServiceImplementation implements UserService {

    private final UserRepository userRepository;

    public UserServiceImplementation(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email);
    }
}
