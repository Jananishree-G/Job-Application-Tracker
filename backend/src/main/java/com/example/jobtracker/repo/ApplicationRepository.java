package com.example.jobtracker.repo;
import com.example.jobtracker.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface ApplicationRepository extends JpaRepository<JobApplication,Long> {
 List<JobApplication> findAllByUserIdOrderByAppliedDateDesc(Long userId);
 Optional<JobApplication> findByIdAndUserId(Long id,Long userId);
}
