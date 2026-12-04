package com.example.jobtracker.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="interviews")
public class Interview {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="application_id") private JobApplication application;
 private LocalDateTime interviewDate;
 @Column(length=100) private String roundName;
 @Column(length=50) private String interviewType;
 @Column(length=2000) private String notes;
 public Long getId(){return id;} public JobApplication getApplication(){return application;} public void setApplication(JobApplication v){application=v;}
 public LocalDateTime getInterviewDate(){return interviewDate;} public void setInterviewDate(LocalDateTime v){interviewDate=v;}
 public String getRoundName(){return roundName;} public void setRoundName(String v){roundName=v;}
 public String getInterviewType(){return interviewType;} public void setInterviewType(String v){interviewType=v;}
 public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
}
