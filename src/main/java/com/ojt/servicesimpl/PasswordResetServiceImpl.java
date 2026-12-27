package com.ojt.servicesimpl;

import com.ojt.model.PasswordResetToken;
import com.ojt.model.User;
import com.ojt.repo.PasswordResetTokenRepository;
import com.ojt.repo.UserRepository;
import com.ojt.services.PasswordResetService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final int TOKEN_BYTES = 32;
    private static final int TOKEN_LIFETIME_MINUTES = 30;
    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.mail.from:}")
    private String fromAddress;

    public PasswordResetServiceImpl(UserRepository userRepository,
                                    PasswordResetTokenRepository tokenRepository,
                                    PasswordEncoder passwordEncoder,
                                    JavaMailSender mailSender) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
    }

    @Override
    @Transactional
    public void requestReset(String email, String baseUrl) {
        if (email == null) {
            return;
        }
        userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT)).ifPresent(user -> {
            tokenRepository.deleteAllByUser(user);
            String rawToken = createToken();
            PasswordResetToken resetToken = new PasswordResetToken();
            resetToken.setUser(user);
            resetToken.setTokenHash(hash(rawToken));
            resetToken.setCreatedAt(LocalDateTime.now());
            resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(TOKEN_LIFETIME_MINUTES));
            tokenRepository.save(resetToken);
            sendResetEmail(user, baseUrl, String.valueOf(resetToken.getId()));
        });
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isTokenValid(String tokenIdString) {
        if (tokenIdString == null || tokenIdString.isBlank()) {
            return false;
        }
        Long tokenId;
        try {
            tokenId = Long.parseLong(tokenIdString);
        } catch (NumberFormatException e) {
            return false;
        }
        return findUsableToken(tokenId).isPresent();
    }

    @Override
    @Transactional
    public boolean resetPassword(String tokenIdString, String newPassword) {
        if (tokenIdString == null || tokenIdString.isBlank()) {
            return false;
        }
        Long tokenId;
        try {
            tokenId = Long.parseLong(tokenIdString);
        } catch (NumberFormatException e) {
            return false;
        }

        var resetToken = findUsableToken(tokenId);
        if (resetToken.isEmpty() || newPassword == null || newPassword.length() < 8) {
            return false;
        }

        PasswordResetToken validToken = resetToken.get();
        User user = validToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        tokenRepository.deleteAllByUser(user);
        return true;
    }

    private java.util.Optional<PasswordResetToken> findUsableToken(Long tokenId) {
        if (tokenId == null) {
            return java.util.Optional.empty();
        }
        return tokenRepository.findById(tokenId)
                .filter(resetToken -> resetToken.getExpiresAt().isAfter(LocalDateTime.now()));
    }

    private String createToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }

    private void sendResetEmail(User user, String baseUrl, String token) {
        String cleanBaseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        SimpleMailMessage message = new SimpleMailMessage();
        if (fromAddress != null && !fromAddress.isBlank()) {
            message.setFrom(fromAddress);
        }
        message.setTo(user.getEmail());
        message.setSubject("Reset your HomeHub password");
        message.setText("Hello " + user.getFullName() + ",\n\n"
                + "Use the link below to choose a new HomeHub password. This link expires in 30 minutes.\n\n"
                + cleanBaseUrl + "/auth/reset-password?token=" + token + "\n\n"
                + "If you did not request this, you can ignore this email.");
        mailSender.send(message);
    }
}
