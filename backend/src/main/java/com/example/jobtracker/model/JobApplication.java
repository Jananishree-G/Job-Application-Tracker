package com.example.jobtracker.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
@Entity @Table(name="job_applications")
public class JobApplication {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="user_id") private User user;
 @Column(nullable=false,length=150) private String companyName;
 @Column(nullable=false,length=150) private String jobRole;
 @Column(length=150) private String location;
 @Column(length=1000) private String jobUrl;
 @Column(length=3000) private String description;
 private LocalDate appliedDate;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private ApplicationStatus status=ApplicationStatus.APPLIED;
 @Column(length=2000) private String notes;
 @Column(nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
 @OneToMany(mappedBy="application",cascade=CascadeType.ALL,orphanRemoval=true)
 @OrderBy("interviewDate ASC") private List<Interview> interviews=new ArrayList<>();
 public Long getId(){return id;} public User getUser(){return user;} public void setUser(User v){user=v;}
 public String getCompanyName(){return companyName;} public void setCompanyName(String v){companyName=v;}
 public String getJobRole(){return jobRole;} public void setJobRole(String v){jobRole=v;}
 public String getLocation(){return location;} public void setLocation(String v){location=v;}
 public String getJobUrl(){return jobUrl;} public void setJobUrl(String v){jobUrl=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public LocalDate getAppliedDate(){return appliedDate;} public void setAppliedDate(LocalDate v){appliedDate=v;}
 public ApplicationStatus getStatus(){return status;} public void setStatus(ApplicationStatus v){status=v;}
 public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
 public List<Interview> getInterviews(){return interviews;}
}
