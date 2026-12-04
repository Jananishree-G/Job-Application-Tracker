package com.example.jobtracker.dto;
import jakarta.validation.constraints.*;
public class AuthDtos {
 public record RegisterRequest(@NotBlank @Size(max=100) String name,@NotBlank @Email @Size(max=180) String email,@NotBlank @Size(min=8,max=72) String password) {}
 public record LoginRequest(@NotBlank @Email String email,@NotBlank String password) {}
 public record AuthResponse(String token,String name,String email) {}
}
