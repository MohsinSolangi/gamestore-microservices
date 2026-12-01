package com.gameStoreApp.AuthService.service;

import com.gameStoreApp.AuthService.entity.User;
import com.gameStoreApp.AuthService.entity.UserPrinciple;
import com.gameStoreApp.AuthService.repository.AuthRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class CustomUserDetailsService implements UserDetailsService {


    @Autowired
    private AuthRepo authRepo;


    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        User user = authRepo.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("Email Not Found"));

        return new UserPrinciple(user);
    }
}
