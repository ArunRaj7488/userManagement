package com.example.usermanagement.security;

import com.example.usermanagement.entity.User;
import com.example.usermanagement.repository.UserRepository;
import com.example.usermanagement.repository.RevokedTokenRepository;
import com.example.usermanagement.service.JwtService;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RevokedTokenRepository revokedTokenRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository,
            RevokedTokenRepository revokedTokenRepository) {

        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.revokedTokenRepository = revokedTokenRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {

            String token = header.substring(7);

            try {

                if (jwtService.isTokenValid(token)) {

                    String email = jwtService.extractEmail(token);
                    String jti = jwtService.extractJti(token);

                    boolean revoked =
                        revokedTokenRepository.existsById(jti);

                    if (!revoked &&
                        SecurityContextHolder.getContext()
                            .getAuthentication() == null) {

                        User user = userRepository
                            .findByEmail(email)
                            .orElse(null);

                        if (user != null) {

                            var authentication =
                                new UsernamePasswordAuthenticationToken(
                                    user.getEmail(),
                                    null,
                                    List.of(
                                        new SimpleGrantedAuthority(
                                            "ROLE_" +
                                            user.getRole().getName()
                                        )
                                    )
                                );

                            SecurityContextHolder.getContext()
                                .setAuthentication(authentication);
                        }
                    }
                }

            } catch (io.jsonwebtoken.JwtException |
                     IllegalArgumentException e) {

                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}