package com.gameStoreApp.AuthService.dto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.validation.annotation.Validated;


@Data
public class RegisterRequest {

    @NotNull(message = "user name is null")
    @NotBlank(message = "username can not be empty")
    @Size(min = 0, max = 20 ,message = "User Name can not be greater then 20 letters")
    private String username;
    @NotNull(message = "password can not be null")
    @NotBlank(message = "Password can not be empty")
    @Size(min = 8, message = "password can not be smaller then 8 characters")
    private String password;
    @NotNull(message = "email can not be null ")
    @NotBlank(message = "email can not be blank")
    @Email(message = "invalid email format")
    private String email;
    @Min(value = 18, message = "user must be 18 years old")
    private int age;

}
