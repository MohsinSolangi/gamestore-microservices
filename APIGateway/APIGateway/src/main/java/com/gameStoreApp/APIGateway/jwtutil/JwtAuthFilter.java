package com.gameStoreApp.APIGateway.jwtutil;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;
    public JwtAuthFilter(JwtUtil jwtUtil) { this.jwtUtil = jwtUtil; }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res,
                                    FilterChain chain) throws ServletException, IOException {
        HttpServletRequest forwarded = new IdentityHeaderRequest(req, null, null); // spoofed headers strip
        String auth = req.getHeader("Authorization");

        if (auth != null && auth.startsWith("Bearer ")) {
            try {
                Claims claims =jwtUtil.parse( auth.substring(7));
                List<String> roles = claims.get("roles", List.class);
                System.out.println("roles ========>"+roles);
                List<GrantedAuthority> authorities = roles.stream()
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());
                System.out.println("authorities======>"+authorities);
                System.out.println("claims subject ====>"+claims.getSubject());

                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(claims.getSubject(), null, authorities));
                System.out.println("forward obj "+forwarded.toString());
                forwarded = new IdentityHeaderRequest(req, claims.getSubject(), String.join(",", roles));
            } catch (JwtException | IllegalArgumentException e) {
                System.out.println("JWT rejected: " + e.getMessage());
            }
        }
        chain.doFilter(forwarded, res);
    }
}