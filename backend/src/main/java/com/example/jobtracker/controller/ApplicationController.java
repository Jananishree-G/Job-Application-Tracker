package com.example.jobtracker.controller;
import com.example.jobtracker.dto.ApplicationDtos.*;
import com.example.jobtracker.model.*;
import com.example.jobtracker.repo.*;
import com.example.jobtracker.service.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@RestController @RequestMapping("/api") @Transactional
public class ApplicationController {
 private final ApplicationRepository apps; private final InterviewRepository interviews; private final CurrentUser current;
 public ApplicationController(ApplicationRepository a,InterviewRepository i,CurrentUser c){apps=a;interviews=i;current=c;}
 @GetMapping("/applications") public List<ApplicationResponse> list(HttpServletRequest r){User u=current.get(r);return apps.findAllByUserIdOrderByAppliedDateDesc(u.getId()).stream().map(this::toResponse).toList();}
 @GetMapping("/applications/{id}") public ApplicationResponse get(@PathVariable Long id,HttpServletRequest r){return toResponse(owned(id,current.get(r)));}
 @PostMapping("/applications") public ResponseEntity<ApplicationResponse> create(@Valid @RequestBody ApplicationRequest req,HttpServletRequest r){
  JobApplication a=new JobApplication();a.setUser(current.get(r));apply(a,req);return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(apps.save(a)));
 }
 @PutMapping("/applications/{id}") public ApplicationResponse update(@PathVariable Long id,@Valid @RequestBody ApplicationRequest req,HttpServletRequest r){
  JobApplication a=owned(id,current.get(r));apply(a,req);return toResponse(apps.save(a));
 }
 @DeleteMapping("/applications/{id}") public ResponseEntity<Void> delete(@PathVariable Long id,HttpServletRequest r){apps.delete(owned(id,current.get(r)));return ResponseEntity.noContent().build();}
 @PostMapping("/applications/{id}/interviews") public ResponseEntity<InterviewResponse> addInterview(@PathVariable Long id,@Valid @RequestBody InterviewRequest req,HttpServletRequest r){
  JobApplication a=owned(id,current.get(r));Interview i=new Interview();i.setApplication(a);apply(i,req);return ResponseEntity.status(HttpStatus.CREATED).body(toInterview(interviews.save(i)));
 }
 @PutMapping("/interviews/{id}") public InterviewResponse updateInterview(@PathVariable Long id,@Valid @RequestBody InterviewRequest req,HttpServletRequest r){
  Interview i=interviews.findByIdAndApplicationUserId(id,current.get(r).getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Interview not found."));apply(i,req);return toInterview(interviews.save(i));
 }
 @DeleteMapping("/interviews/{id}") public ResponseEntity<Void> deleteInterview(@PathVariable Long id,HttpServletRequest r){
  Interview i=interviews.findByIdAndApplicationUserId(id,current.get(r).getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Interview not found."));interviews.delete(i);return ResponseEntity.noContent().build();
 }
 @GetMapping("/dashboard") public DashboardResponse dashboard(HttpServletRequest r){
  var list=apps.findAllByUserIdOrderByAppliedDateDesc(current.get(r).getId());
  return new DashboardResponse(list.size(),count(list,ApplicationStatus.APPLIED),count(list,ApplicationStatus.INTERVIEW),count(list,ApplicationStatus.OFFER),count(list,ApplicationStatus.REJECTED),count(list,ApplicationStatus.WITHDRAWN));
 }
 private long count(List<JobApplication> list,ApplicationStatus s){return list.stream().filter(a->a.getStatus()==s).count();}
 private JobApplication owned(Long id,User user){return apps.findByIdAndUserId(id,user.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Application not found."));}
 private void apply(JobApplication a,ApplicationRequest r){a.setCompanyName(r.companyName().trim());a.setJobRole(r.jobRole().trim());a.setLocation(r.location());a.setJobUrl(r.jobUrl());a.setDescription(r.description());a.setAppliedDate(r.appliedDate());a.setStatus(r.status());a.setNotes(r.notes());}
 private void apply(Interview i,InterviewRequest r){i.setInterviewDate(r.interviewDate());i.setRoundName(r.roundName());i.setInterviewType(r.interviewType());i.setNotes(r.notes());}
 private ApplicationResponse toResponse(JobApplication a){return new ApplicationResponse(a.getId(),a.getCompanyName(),a.getJobRole(),a.getLocation(),a.getJobUrl(),a.getDescription(),a.getAppliedDate(),a.getStatus(),a.getNotes(),a.getInterviews().stream().map(this::toInterview).toList());}
 private InterviewResponse toInterview(Interview i){return new InterviewResponse(i.getId(),i.getInterviewDate(),i.getRoundName(),i.getInterviewType(),i.getNotes());}
}
