package com.ojt.servicesimpl;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ojt.dto.ChangePasswordRequest;
import com.ojt.dto.UpdateProfileRequest;
import com.ojt.exception.EmailAlreadyExistsException;
import com.ojt.exception.InvalidPasswordException;
import com.ojt.model.User;
import com.ojt.repo.UserRepository;
import com.ojt.services.ProfileService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfileServiceImpl implements ProfileService {

    private static final String USER_NOT_FOUND = "User account not found";
    private static final String EMAIL_TAKEN = "An account with this email already exists";
    private static final String CURRENT_PASSWORD_WRONG = "Current password is incorrect";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User getProfile(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(USER_NOT_FOUND));
    }

    @Override
    @Transactional
    public User updateProfile(Long userId, UpdateProfileRequest request) {
        User user = getProfile(userId);

        String normalizedEmail = request.getEmail() == null
                ? ""
                : request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailAndUserIdNot(normalizedEmail, userId)) {
            throw new EmailAlreadyExistsException(EMAIL_TAKEN);
        }

        user.setFullName(request.getFullName().trim());
        user.setPhone(request.getPhone().trim());
        user.setEmail(normalizedEmail);

        try {
            return userRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            throw new EmailAlreadyExistsException(EMAIL_TAKEN);
        }
    }

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = getProfile(userId);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new InvalidPasswordException(CURRENT_PASSWORD_WRONG);
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}
