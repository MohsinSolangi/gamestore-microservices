package com.gameStoreApp.AuthService.service;

import com.gameStoreApp.AuthService.dto.AuthResponse;
import com.gameStoreApp.AuthService.dto.LoginRequest;
import com.gameStoreApp.AuthService.dto.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest registerRequest);
    AuthResponse login(LoginRequest loginRequest);
}
