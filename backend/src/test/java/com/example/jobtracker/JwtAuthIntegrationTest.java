package com.example.jobtracker;

import com.example.jobtracker.model.User;
import com.example.jobtracker.repo.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class JwtAuthIntegrationTest {

    private static final String TEST_JWT_SECRET = generateSecret();

    private static String generateSecret() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) {
        registry.add("app.jwt.secret", () -> TEST_JWT_SECRET);
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private UserRepository users;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private EntityManager entityManager;

    private void syncDbContext() {
        entityManager.flush();
        entityManager.clear();
    }

    private String registerAndGetToken(String name, String email, String password) throws Exception {
        MvcResult res = mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "name", name,
                                "email", email,
                                "password", password))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token", not(emptyOrNullString())))
                .andExpect(jsonPath("$.email", is(email.toLowerCase())))
                .andReturn();
        return json.readTree(res.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    void registrationStoresBcryptHashAndLoginIssuesValidJwt() throws Exception {
        String email = "jwt.verify+" + System.nanoTime() + "@example.com";
        String rawPassword = "StrongPassword123!";

        String registerToken = registerAndGetToken("Alice", email, rawPassword);
        User saved = users.findByEmailIgnoreCase(email).orElseThrow();

        assertNotEquals(rawPassword, saved.getPasswordHash());
        assertTrue(saved.getPasswordHash().startsWith("$2"));
        assertTrue(encoder.matches(rawPassword, saved.getPasswordHash()));
        assertFalse(registerToken.isBlank());

        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "name", "Alice",
                                "email", email,
                                "password", rawPassword))))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "email", email,
                                "password", rawPassword))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyOrNullString())))
                .andExpect(jsonPath("$.name", is("Alice")))
                .andExpect(jsonPath("$.email", is(email)));

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "email", email,
                                "password", "WrongPassword123!"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unauthorizedRequestsReturn401ForMissingInvalidExpiredAndDeletedUsers() throws Exception {
        mvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")));

        mvc.perform(get("/api/applications")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/dashboard")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Acme\",\"jobRole\":\"Dev\",\"status\":\"APPLIED\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/applications/1")).andExpect(status().isUnauthorized());
        mvc.perform(put("/api/applications/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Acme\",\"jobRole\":\"Dev\",\"status\":\"APPLIED\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/applications/1")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/applications/1/interviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roundName\":\"Tech\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/interviews/1")).andExpect(status().isUnauthorized());

        mvc.perform(get("/api/applications").header("Authorization", "Basic abc"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/applications").header("Authorization", "Bearer   "))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/applications").header("Authorization", "Bearer not.a.valid.jwt"))
                .andExpect(status().isUnauthorized());

        SecretKey key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(TEST_JWT_SECRET));
        String expired = Jwts.builder()
                .subject("1")
                .issuedAt(Date.from(Instant.now().minus(8, ChronoUnit.DAYS)))
                .expiration(Date.from(Instant.now().minus(1, ChronoUnit.DAYS)))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
        mvc.perform(get("/api/applications").header("Authorization", "Bearer " + expired))
                .andExpect(status().isUnauthorized());

        String nonExistentUserToken = Jwts.builder()
                .subject("999999999")
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plus(1, ChronoUnit.DAYS)))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
        mvc.perform(get("/api/applications").header("Authorization", "Bearer " + nonExistentUserToken))
                .andExpect(status().isUnauthorized());

        String email = "deleted." + System.nanoTime() + "@example.com";
        String token = registerAndGetToken("Temp User", email, "Password123!");
        User saved = users.findByEmailIgnoreCase(email).orElseThrow();
        users.delete(saved);
        users.flush();

        mvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void enforcesStrictUserIsolationAcrossApplicationsInterviewsAndDashboard() throws Exception {
        String emailA = "usera." + System.nanoTime() + "@example.com";
        String emailB = "userb." + System.nanoTime() + "@example.com";
        String tokenA = registerAndGetToken("User A", emailA, "Password123!");
        String tokenB = registerAndGetToken("User B", emailB, "Password123!");
        Long userBId = users.findByEmailIgnoreCase(emailB).orElseThrow().getId();

        // Even if payload attempts to pass userId, backend must ignore it and use JWT user
        MvcResult createA = mvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "userId", userBId,
                                "companyName", "Alpha Corp",
                                "jobRole", "Backend Engineer",
                                "appliedDate", "2026-12-01",
                                "status", "INTERVIEW"))))
                .andExpect(status().isCreated())
                .andReturn();
        long appAId = json.readTree(createA.getResponse().getContentAsString()).get("id").asLong();

        MvcResult createIntA = mvc.perform(post("/api/applications/" + appAId + "/interviews")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "roundName", "System Design",
                                "interviewType", "Online",
                                "notes", "Prepare caching"))))
                .andExpect(status().isCreated())
                .andReturn();
        long intAId = json.readTree(createIntA.getResponse().getContentAsString()).get("id").asLong();
        syncDbContext();

        mvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "companyName", "Beta Labs",
                                "jobRole", "Full Stack Dev",
                                "appliedDate", "2026-12-02",
                                "status", "APPLIED"))))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "companyName", "Gamma Cloud",
                                "jobRole", "SRE",
                                "appliedDate", "2026-12-03",
                                "status", "OFFER"))))
                .andExpect(status().isCreated());

        // User A sees only User A's application and interview
        MvcResult listA = mvc.perform(get("/api/applications")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].companyName", is("Alpha Corp")))
                .andExpect(jsonPath("$[0].interviews", hasSize(1)))
                .andReturn();
        assertEquals(appAId, json.readTree(listA.getResponse().getContentAsString()).get(0).get("id").asLong());

        // User B sees only User B's 2 applications
        mvc.perform(get("/api/applications")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].companyName", containsInAnyOrder("Beta Labs", "Gamma Cloud")));

        // User B cannot view, edit, delete, or add interviews to User A's application or interview
        mvc.perform(get("/api/applications/" + appAId).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());
        mvc.perform(put("/api/applications/" + appAId)
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "companyName", "Hacked",
                                "jobRole", "Hacked",
                                "status", "REJECTED"))))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/applications/" + appAId).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/applications/" + appAId + "/interviews")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roundName\":\"Unauthorized\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(put("/api/interviews/" + intAId)
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roundName\":\"Tampered\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/interviews/" + intAId).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        // Dashboard stats are isolated per user
        mvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(1)))
                .andExpect(jsonPath("$.interview", is(1)))
                .andExpect(jsonPath("$.applied", is(0)))
                .andExpect(jsonPath("$.offers", is(0)));

        mvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.applied", is(1)))
                .andExpect(jsonPath("$.offers", is(1)))
                .andExpect(jsonPath("$.interview", is(0)));

        syncDbContext();

        // Owner CAN update and delete their own interview and application
        mvc.perform(put("/api/interviews/" + intAId)
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "roundName", "Final Round",
                                "interviewType", "In person"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roundName", is("Final Round")));

        mvc.perform(delete("/api/interviews/" + intAId).header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isNoContent());
        syncDbContext();

        mvc.perform(get("/api/applications/" + appAId).header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.interviews", hasSize(0)));

        mvc.perform(put("/api/applications/" + appAId)
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "companyName", "Alpha Corp",
                                "jobRole", "Senior Backend Engineer",
                                "status", "OFFER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("OFFER")));

        mvc.perform(delete("/api/applications/" + appAId).header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isNoContent());
        syncDbContext();

        mvc.perform(get("/api/applications/" + appAId).header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isNotFound());
    }
}
