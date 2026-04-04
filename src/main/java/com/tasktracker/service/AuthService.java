package com.tasktracker.service;

import com.tasktracker.dto.auth.AuthResponse;
import com.tasktracker.dto.auth.LoginRequest;
import com.tasktracker.dto.auth.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
