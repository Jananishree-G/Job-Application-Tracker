package com.example.jobtracker.repo;
import com.example.jobtracker.model.Interview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface InterviewRepository extends JpaRepository<Interview,Long> {
 Optional<Interview> findByIdAndApplicationUserId(Long id,Long userId);
}
