package com.ojt.services;

import com.ojt.dto.RegisterRequest;
import com.ojt.model.User;

public interface AuthService {

    User register(RegisterRequest request);
}
