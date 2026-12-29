package com.example.jobtracker.service;

import com.example.jobtracker.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private String base64Secret;
    private SecretKey signingKey;
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        byte[] bytes = new byte[64];
        new SecureRandom().nextBytes(bytes);
        base64Secret = Base64.getEncoder().encodeToString(bytes);
        signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
        jwtService = new JwtService(base64Secret);
    }

    private User userWithId(Long id) throws Exception {
        User user = new User();
        Field idField = User.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(user, id);
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setPasswordHash("hashed");
        return user;
    }

    @Test
    void generatesHs256TokenWithUserIdSubjectAndSevenDayExpiration() throws Exception {
        User user = userWithId(42L);
        String token = jwtService.generateToken(user);

        Jws<Claims> parsed = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token);

        assertEquals("HS256", parsed.getHeader().getAlgorithm());
        assertEquals("42", parsed.getPayload().getSubject());
        assertNotNull(parsed.getPayload().getIssuedAt());
        assertNotNull(parsed.getPayload().getExpiration());

        long ttlSeconds = ChronoUnit.SECONDS.between(
                parsed.getPayload().getIssuedAt().toInstant(),
                parsed.getPayload().getExpiration().toInstant());
        assertEquals(7L * 24 * 60 * 60, ttlSeconds);
        assertEquals(42L, jwtService.extractUserId(token));
    }

    @Test
    void rejectsExpiredToken() {
        Instant past = Instant.now().minus(1, ChronoUnit.HOURS);
        String expired = Jwts.builder()
                .subject("42")
                .issuedAt(Date.from(past.minus(7, ChronoUnit.DAYS)))
                .expiration(Date.from(past))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();

        assertThrows(ExpiredJwtException.class, () -> jwtService.extractUserId(expired));
    }

    @Test
    void rejectsTamperedToken() throws Exception {
        String token = jwtService.generateToken(userWithId(42L));
        String[] parts = token.split("\\.");
        assertEquals(3, parts.length);
        char last = parts[2].charAt(parts[2].length() - 1);
        char replacement = last == 'a' ? 'b' : 'a';
        String tampered = parts[0] + "." + parts[1] + "." + parts[2].substring(0, parts[2].length() - 1) + replacement;

        assertThrows(SignatureException.class, () -> jwtService.extractUserId(tampered));
    }

    @Test
    void rejectsMalformedAndUnsignedTokens() {
        assertThrows(MalformedJwtException.class, () -> jwtService.extractUserId("not-a-jwt"));
        assertThrows(IllegalArgumentException.class, () -> jwtService.extractUserId("   "));

        String algNonePayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"none\"}".getBytes(StandardCharsets.UTF_8))
                + "."
                + Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"42\"}".getBytes(StandardCharsets.UTF_8))
                + ".";
        assertThrows(JwtException.class, () -> jwtService.extractUserId(algNonePayload));
    }

    @Test
    void rejectsTokenSignedWithDifferentKeyOrAlgorithmOrMissingExpiration() {
        byte[] otherBytes = new byte[64];
        new SecureRandom().nextBytes(otherBytes);
        SecretKey otherKey = Keys.hmacShaKeyFor(otherBytes);

        String wrongKeyToken = Jwts.builder()
                .subject("42")
                .expiration(Date.from(Instant.now().plus(1, ChronoUnit.DAYS)))
                .signWith(otherKey, Jwts.SIG.HS256)
                .compact();
        assertThrows(SignatureException.class, () -> jwtService.extractUserId(wrongKeyToken));

        String wrongAlgToken = Jwts.builder()
                .subject("42")
                .expiration(Date.from(Instant.now().plus(1, ChronoUnit.DAYS)))
                .signWith(signingKey, Jwts.SIG.HS512)
                .compact();
        assertThrows(JwtException.class, () -> jwtService.extractUserId(wrongAlgToken));

        String noExpToken = Jwts.builder()
                .subject("42")
                .issuedAt(new Date())
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
        assertThrows(JwtException.class, () -> jwtService.extractUserId(noExpToken));
    }

    @Test
    void rejectsInvalidSubjectAndWeakSecrets() {
        String nonNumericSub = Jwts.builder()
                .subject("abc")
                .expiration(Date.from(Instant.now().plus(1, ChronoUnit.DAYS)))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
        assertThrows(IllegalArgumentException.class, () -> jwtService.extractUserId(nonNumericSub));

        assertThrows(IllegalStateException.class, () -> new JwtService(""));
        String shortSecret = Base64.getEncoder().encodeToString(new byte[16]);
        assertThrows(IllegalStateException.class, () -> new JwtService(shortSecret));
        assertThrows(IllegalArgumentException.class, () -> jwtService.generateToken(new User()));
    }
}
