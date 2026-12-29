package com.example.jobtracker.service;

import com.example.jobtracker.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
public class JwtService {

    private static final long EXPIRATION_DAYS = 7L;
    private static final int MIN_HS256_KEY_BYTES = 32;

    private final SecretKey signingKey;

    public JwtService(@Value("${app.jwt.secret}") String secret) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("JWT_SECRET environment variable must be set and non-empty.");
        }
        byte[] keyBytes = Decoders.BASE64.decode(secret.trim());
        if (keyBytes.length < MIN_HS256_KEY_BYTES) {
            throw new IllegalStateException("JWT_SECRET must decode to at least 256 bits (32 bytes) for HS256.");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    /** Generate a 7-day HS256 JWT storing the user's ID in the subject claim. */
    public String generateToken(User user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("Cannot generate JWT for a user without an ID.");
        }

        Instant now = Instant.now();

        return Jwts.builder()
                .subject(user.getId().toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(EXPIRATION_DAYS, ChronoUnit.DAYS)))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    /** Validate signature, algorithm, expiration, and extract the authenticated user's ID. */
    public Long extractUserId(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("JWT token must not be blank.");
        }

        Jws<Claims> jws = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token);

        if (!Jwts.SIG.HS256.getId().equals(jws.getHeader().getAlgorithm())) {
            throw new MalformedJwtException("Unexpected JWT signing algorithm.");
        }

        Claims claims = jws.getPayload();
        if (claims.getExpiration() == null) {
            throw new JwtException("JWT token is missing expiration.");
        }

        String subject = claims.getSubject();
        if (subject == null || subject.isBlank()) {
            throw new MalformedJwtException("JWT token is missing subject.");
        }

        long userId = Long.parseLong(subject.trim());
        if (userId <= 0) {
            throw new MalformedJwtException("JWT token contains an invalid user ID.");
        }
        return userId;
    }
}
