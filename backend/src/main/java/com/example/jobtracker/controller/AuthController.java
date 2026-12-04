package com.example.jobtracker.controller;
import com.example.jobtracker.dto.AuthDtos.*;
import com.example.jobtracker.model.*;
import com.example.jobtracker.repo.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.UUID;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UserRepository users; private final AuthTokenRepository tokens; private final PasswordEncoder encoder;
 public AuthController(UserRepository u,AuthTokenRepository t,PasswordEncoder e){users=u;tokens=t;encoder=e;}
 @PostMapping("/register") public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req){
  String email=req.email().trim().toLowerCase();
  if(users.existsByEmailIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.CONFLICT,"An account with this email already exists.");
  User user=new User();user.setName(req.name().trim());user.setEmail(email);user.setPasswordHash(encoder.encode(req.password()));users.save(user);
  return ResponseEntity.status(HttpStatus.CREATED).body(issue(user));
 }
 @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest req){
  User user=users.findByEmailIgnoreCase(req.email().trim()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password."));
  if(!encoder.matches(req.password(),user.getPasswordHash())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password.");
  return issue(user);
 }
 private AuthResponse issue(User user){String value=UUID.randomUUID().toString();tokens.save(new AuthToken(value,user,LocalDateTime.now().plusDays(7)));return new AuthResponse(value,user.getName(),user.getEmail());}
}
