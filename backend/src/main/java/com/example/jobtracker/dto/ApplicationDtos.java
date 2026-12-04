package com.example.jobtracker.dto;
import com.example.jobtracker.model.ApplicationStatus;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
public class ApplicationDtos {
 public record ApplicationRequest(@NotBlank @Size(max=150) String companyName,@NotBlank @Size(max=150) String jobRole,
  @Size(max=150) String location,@Size(max=1000) String jobUrl,@Size(max=3000) String description,
  LocalDate appliedDate,@NotNull ApplicationStatus status,@Size(max=2000) String notes) {}
 public record InterviewRequest(LocalDateTime interviewDate,@Size(max=100) String roundName,@Size(max=50) String interviewType,@Size(max=2000) String notes) {}
 public record InterviewResponse(Long id,LocalDateTime interviewDate,String roundName,String interviewType,String notes) {}
 public record ApplicationResponse(Long id,String companyName,String jobRole,String location,String jobUrl,String description,
  LocalDate appliedDate,ApplicationStatus status,String notes,List<InterviewResponse> interviews) {}
 public record DashboardResponse(long total,long applied,long interview,long offers,long rejected,long withdrawn) {}
}
