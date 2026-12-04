package com.example.jobtracker.repo;
import com.example.jobtracker.model.AuthToken;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AuthTokenRepository extends JpaRepository<AuthToken,String> {}
