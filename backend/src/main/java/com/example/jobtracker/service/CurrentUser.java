package com.example.jobtracker.service;

import com.example.jobtracker.model.User;
import com.example.jobtracker.repo.UserRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CurrentUser {

    private static final String BEARER_PREFIX = "Bearer ";

    private final UserRepository users;
    private final JwtService jwtService;

    public CurrentUser(UserRepository users, JwtService jwtService) {
        this.users = users;
        this.jwtService = jwtService;
    }

    /** Resolve and verify the authenticated user from the Authorization Bearer JWT. */
    public User get(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || header.length() < BEARER_PREFIX.length()
                || !header.substring(0, BEARER_PREFIX.length()).equalsIgnoreCase(BEARER_PREFIX)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in.");
        }

        String token = header.substring(BEARER_PREFIX.length()).trim();
        if (token.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token. Please log in again.");
        }

        try {
            Long userId = jwtService.extractUserId(token);
            return users.findById(userId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.UNAUTHORIZED,
                            "User not found. Please log in again."));
        } catch (JwtException | IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired token. Please log in again.");
        }
    }
}
