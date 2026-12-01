package com.gameStoreApp.AuthService.exception;

import com.gameStoreApp.AuthService.dto.AuthResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
        ResponseEntity<Map<String,String>> handleValidationErrors(MethodArgumentNotValidException ex){
            Map<String,String> errors = new HashMap<>();
            ex.getBindingResult().getFieldErrors().forEach((error->
                    errors.put(error.getField(),error.getDefaultMessage())));
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<AuthResponse> handleBadCredentials(BadCredentialsException ex){
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new AuthResponse(null,"Invalid username or password"));
        }


        }

