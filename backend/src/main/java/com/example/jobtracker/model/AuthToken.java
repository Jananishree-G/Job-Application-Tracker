package com.example.jobtracker.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="auth_tokens")
public class AuthToken {
 @Id @Column(length=36) private String token;
 @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="user_id") private User user;
 @Column(nullable=false) private LocalDateTime expiresAt;
 protected AuthToken(){}
 public AuthToken(String token,User user,LocalDateTime expiresAt){this.token=token;this.user=user;this.expiresAt=expiresAt;}
 public String getToken(){return token;} public User getUser(){return user;} public LocalDateTime getExpiresAt(){return expiresAt;}
}
