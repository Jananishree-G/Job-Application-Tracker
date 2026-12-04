package com.example.jobtracker.service;
import com.example.jobtracker.model.User;
import com.example.jobtracker.repo.AuthTokenRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
@Component
public class CurrentUser {
 private final AuthTokenRepository tokens;
 public CurrentUser(AuthTokenRepository tokens){this.tokens=tokens;}
 public User get(HttpServletRequest request){
  String header=request.getHeader("Authorization");
  if(header==null||!header.startsWith("Bearer ")) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Please log in.");
  String raw=header.substring(7).trim();
  var token=tokens.findById(raw).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Session expired. Please log in again."));
  if(token.getExpiresAt().isBefore(LocalDateTime.now())) {tokens.delete(token); throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Session expired. Please log in again.");}
  return token.getUser();
 }
}
