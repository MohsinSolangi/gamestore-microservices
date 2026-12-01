package com.gameStoreApp.AuthService.service;

import com.gameStoreApp.AuthService.dto.AuthResponse;
import com.gameStoreApp.AuthService.dto.LoginRequest;
import com.gameStoreApp.AuthService.dto.RegisterRequest;
import com.gameStoreApp.AuthService.entity.User;
import com.gameStoreApp.AuthService.mapper.UserMapper;
import com.gameStoreApp.AuthService.repository.AuthRepo;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImp implements AuthService {
     private final AuthRepo authRepo;
     private final PasswordEncoder passwordEncoder;
     private final AuthenticationManager authenticationManager;
     private final JwtService jwtService;

     public AuthServiceImp(AuthRepo authRepo, PasswordEncoder passwordEncoder, JwtService jwtService,AuthenticationManager authenticationManager) {
         this.authRepo = authRepo;
         this.passwordEncoder = passwordEncoder;
         this.jwtService = jwtService;
         this.authenticationManager = authenticationManager;
     }

    @Override
    public AuthResponse register(RegisterRequest registerRequest) {

        if (authRepo.findByEmail(registerRequest.getEmail()).isPresent()) {
            return UserMapper.toAuthResponse(null, "Email Already Exists");
        }

        String encodedPassword = passwordEncoder.encode(registerRequest.getPassword());
        User user = UserMapper.toEntity(registerRequest, encodedPassword);
        authRepo.save(user);

        return UserMapper.toAuthResponse(null, "User Registered Successfully");
    }
    @Override
    public AuthResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        String token = jwtService.generateToken(
                loginRequest.getEmail(),
                authentication.getAuthorities()
        );

        return UserMapper.toAuthResponse(token, "Login Successful");
    }
}
