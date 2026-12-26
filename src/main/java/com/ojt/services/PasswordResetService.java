package com.ojt.services;

public interface PasswordResetService {

    void requestReset(String email, String baseUrl);

    boolean isTokenValid(String token);

    boolean resetPassword(String token, String newPassword);
}
