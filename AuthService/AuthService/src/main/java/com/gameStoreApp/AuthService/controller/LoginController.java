package com.gameStoreApp.AuthService.controller;
import com.gameStoreApp.AuthService.dto.AuthResponse;
import com.gameStoreApp.AuthService.dto.LoginRequest;
import com.gameStoreApp.AuthService.dto.RegisterRequest;
import com.gameStoreApp.AuthService.service.AuthServiceImp;
import com.gameStoreApp.AuthService.service.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class LoginController {


    final private AuthServiceImp authServiceImp;


    private LoginController(AuthServiceImp authServiceImp) {
        this.authServiceImp = authServiceImp;
    }

   @PostMapping("/login")
   public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest){
       System.out.println("inside login method =========>");
        AuthResponse authResponse = authServiceImp.login(loginRequest);
        return ResponseEntity.ok(authResponse);
   }



    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {

        AuthResponse authResponse = authServiceImp.register(registerRequest);
        return ResponseEntity.ok(authResponse);
    }

}
