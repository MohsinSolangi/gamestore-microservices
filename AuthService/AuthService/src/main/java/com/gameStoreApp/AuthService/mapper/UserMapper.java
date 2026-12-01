package com.gameStoreApp.AuthService.mapper;

import com.gameStoreApp.AuthService.dto.AuthResponse;
import com.gameStoreApp.AuthService.dto.RegisterRequest;
import com.gameStoreApp.AuthService.entity.User;

public class UserMapper {

    // DTO → Entity
    public static User toEntity(RegisterRequest dto, String encodedPassword) {
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(encodedPassword);
        user.setAge(dto.getAge());
        user.setRole(User.Role.USER);
        return user;
    }

    // Entity → DTO (response ke liye)
    public static AuthResponse toAuthResponse(String token, String message) {
        return new AuthResponse(token, message);
    }
}
