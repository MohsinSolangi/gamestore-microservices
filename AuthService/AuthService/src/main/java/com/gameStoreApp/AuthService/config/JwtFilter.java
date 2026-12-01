package com.gameStoreApp.AuthService.config;

import com.gameStoreApp.AuthService.service.CustomUserDetailsService;
import com.gameStoreApp.AuthService.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;


    @Autowired
    ApplicationContext applicationContext;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
    String authHeader = request.getHeader("Authorization");
    String token = null;
    String username = null;
    if(authHeader !=null && authHeader.startsWith("Bearer ")){
        token = authHeader.substring(7);
    try{
        username =jwtService.extractUserName(token);
    }catch(Exception e){

        response.sendError(HttpServletResponse.SC_UNAUTHORIZED,"Invalid token");
    }

    if(username != null && SecurityContextHolder.getContext().getAuthentication() == null){
        System.out.println("inside security context if ");
    try{
        UserDetails userDetails  = (UserDetails) applicationContext.getBean(CustomUserDetailsService.class).loadUserByUsername(username);
        System.out.println("inside try");
        if(jwtService.validateToken(token,userDetails)){
            System.out.println("inside validate token");
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

        SecurityContextHolder.getContext().setAuthentication(authToken);

        }else {
            System.out.println("Token validation failed");
        }
        System.out.println("token validated");
    } catch (Exception e) {
            System.out.println("Error during authentication: " + e.getMessage());
            e.  printStackTrace();
        }


        System.out.println("req forwarded");
    }

    }

        filterChain.doFilter(request, response);

    }
}
