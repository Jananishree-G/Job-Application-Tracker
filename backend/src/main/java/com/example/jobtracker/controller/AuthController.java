
package com.example.jobtracker.controller;

import com.example.jobtracker.dto.AuthDtos.*;
import com.example.jobtracker.model.User;
import com.example.jobtracker.repo.UserRepository;
import com.example.jobtracker.service.JwtService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

 private final UserRepository users;
 private final PasswordEncoder encoder;
 private final JwtService jwtService;

 public AuthController(
         UserRepository users,
         PasswordEncoder encoder,
         JwtService jwtService) {
  this.users = users;
  this.encoder = encoder;
  this.jwtService = jwtService;
 }

 @PostMapping("/register")
 public ResponseEntity<AuthResponse> register(
         @Valid @RequestBody RegisterRequest req) {

  String email = req.email().trim().toLowerCase();

  if (users.existsByEmailIgnoreCase(email)) {
   throw new ResponseStatusException(
           HttpStatus.CONFLICT,
           "An account with this email already exists."
   );
  }

  User user = new User();
  user.setName(req.name().trim());
  user.setEmail(email);
  user.setPasswordHash(encoder.encode(req.password()));

  User savedUser = users.save(user);

  return ResponseEntity
          .status(HttpStatus.CREATED)
          .body(issue(savedUser));
 }

 @PostMapping("/login")
 public AuthResponse login(
         @Valid @RequestBody LoginRequest req) {

  User user = users.findByEmailIgnoreCase(
          req.email().trim()
  ).orElseThrow(() ->
          new ResponseStatusException(
                  HttpStatus.UNAUTHORIZED,
                  "Invalid email or password."
          )
  );

  if (!encoder.matches(
          req.password(),
          user.getPasswordHash())) {

   throw new ResponseStatusException(
           HttpStatus.UNAUTHORIZED,
           "Invalid email or password."
   );
  }

  return issue(user);
 }

 private AuthResponse issue(User user) {

  String token = jwtService.generateToken(user);

  return new AuthResponse(
          token,
          user.getName(),
          user.getEmail()
  );
 }
}
