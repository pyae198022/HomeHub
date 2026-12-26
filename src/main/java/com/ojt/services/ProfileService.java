package com.ojt.services;

import com.ojt.dto.ChangePasswordRequest;
import com.ojt.dto.UpdateProfileRequest;
import com.ojt.model.User;

public interface ProfileService {

    User getProfile(Long userId);

    User updateProfile(Long userId, UpdateProfileRequest request);

    void changePassword(Long userId, ChangePasswordRequest request);
}
