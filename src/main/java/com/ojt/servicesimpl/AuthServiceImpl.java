package com.ojt.servicesimpl;

import com.ojt.dto.RegisterRequest;
import com.ojt.enums.UserRole;
import com.ojt.enums.UserStatus;
import com.ojt.exception.EmailAlreadyExistsException;
import com.ojt.exception.InvalidRegistrationException;
import com.ojt.model.User;
import com.ojt.repo.UserRepository;
import com.ojt.services.AuthService;

import lombok.RequiredArgsConstructor;

import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String ROLE_NOT_ALLOWED =
            "Registration is only allowed for BUYER or SELLER accounts";
    private static final String PASSWORDS_DO_NOT_MATCH = "Passwords do not match";
    private static final String EMAIL_REQUIRED = "Email is required";
    private static final String EMAIL_TAKEN = "An account with this email already exists";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    @Override
    @Transactional
    public User register(RegisterRequest request) {
        if (request == null) {
            throw new InvalidRegistrationException("Registration data is required");
        }

        // Re-check the role because form input is never trusted on its own.
        UserRole role = request.getRole();
        if (role != UserRole.BUYER && role != UserRole.SELLER) {
            throw new InvalidRegistrationException(ROLE_NOT_ALLOWED);
        }

        // Re-check password confirmation independently of DTO validation.
        String password = request.getPassword();
        String confirmPassword = request.getConfirmPassword();
        if (password == null || confirmPassword == null || !password.equals(confirmPassword)) {
            throw new InvalidRegistrationException(PASSWORDS_DO_NOT_MATCH);
        }

        // Normalize email before both the duplicate check and the save.
        String email = request.getEmail() == null
                ? null
                : request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (email == null || email.isBlank()) {
            throw new InvalidRegistrationException(EMAIL_REQUIRED);
        }

        // The database unique constraint remains the final duplicate guard.
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(EMAIL_TAKEN);
        }

        // Map only the required fields; entity callbacks assign timestamps.
        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(email);
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);

        try {
            return userRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            // Translate a concurrent insert that won the unique-key race.
            throw new EmailAlreadyExistsException(EMAIL_TAKEN);
        }
    }
}
