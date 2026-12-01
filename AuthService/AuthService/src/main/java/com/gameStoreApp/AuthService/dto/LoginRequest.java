package com.gameStoreApp.AuthService.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.stereotype.Component;


@Data
public class LoginRequest {

    @NotBlank(message = "email can not be empty")
    @NotNull(message = "email can not be null")
    private String email;
    @NotBlank(message = "password can not be empty")
    @NotNull(message = "password can not be null")
    private String password;
}
