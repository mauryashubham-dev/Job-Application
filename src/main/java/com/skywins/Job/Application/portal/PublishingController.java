package com.skywins.Job.Application.portal;
import com.skywins.Job.Application.user.*;
import com.skywins.Job.Application.company.*;
import com.skywins.Job.Application.job.*;
import com.skywins.Job.Application.review.*;
import java.util.*;
import lombok.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import static com.skywins.Job.Application.portal.Access.*;

import com.skywins.Job.Application.job.dto.JobResponse;
import com.skywins.Job.Application.review.dto.ReviewResponse;
import com.skywins.Job.Application.savedjob.SavedJobRepository;
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Transactional
public class PublishingController {
 private final JobRepository jobs;
 private final CompanyRepository companies;
 private final ReviewRepository reviews;
 private final SavedJobRepository saved;
 private final UserRepository users;

 @PostMapping("/companies")
 public Company create(@RequestAttribute User account,@RequestBody Company data){
 allow(admin(account)); Company c=new Company(); updateCompany(c,data);return companies.save(c);
 }
 @PutMapping("/companies/{id}")
 public void edit(@RequestAttribute User account,@PathVariable Long id,@RequestBody Company data){
 Company c=require(companies.findById(id)); allow(admin(account)||owns(account,c)); updateCompany(c,data);
 }
 private void updateCompany(Company c,Company data){
 check(text(data.getName()));c.setName(data.getName());c.setDescription(data.getDescription());c.setIndustry(data.getIndustry());c.setLocation(data.getLocation());c.setLogoUrl(data.getLogoUrl());
 }
 @DeleteMapping("/companies/{id}")
 public void remove(@RequestAttribute User account,@PathVariable Long id){
 allow(admin(account)); Company c=require(companies.findById(id));check(c.getOwnerId()==null && c.getJobs().isEmpty()&&c.getReviews().isEmpty());companies.delete(c);
 }
 @PutMapping("/companies/{id}/owner/{userId}")
 public void assign(@RequestAttribute User account,@PathVariable Long id,@PathVariable Long userId){
 allow(admin(account));Company c=require(companies.findById(id));User owner=require(users.findById(userId));
 check("COMPANY".equals(owner.getRole()) && c.getOwnerId()==null && (owner.getCompanyId()==null || owner.getCompanyId().equals(id)));
 c.setOwnerId(userId);owner.setCompanyId(id);
 }
 @PostMapping("/jobs")
 public JobResponse post(@RequestAttribute User account,@RequestBody Job data){
 Long id=admin(account)&&data.getCompany()!=null?data.getCompany().getId():account.getCompanyId();
 allow(id!=null);Company c=require(companies.findById(id));allow(admin(account)||owns(account,c));
 Job j=Job.builder().company(c).build();copy(j,data);return JobResponse.from(jobs.save(j));
 }
 @PutMapping("/jobs/{id}")
 public JobResponse change(@RequestAttribute User account,@PathVariable Long id,@RequestBody Job data){
 Job j=require(jobs.findById(id));allow(admin(account)||owns(account,j.getCompany()));copy(j,data);return JobResponse.from(j);
 }
 private void copy(Job j,Job d){
 check(text(d.getTitle())&&text(d.getLocation())&&text(d.getDescription()));
 if(d.getMinExperience()!=null && d.getMaxExperience()!=null)check(d.getMinExperience()>=0 && d.getMaxExperience()>=d.getMinExperience());
 j.setTitle(d.getTitle());j.setDescription(d.getDescription());j.setLocation(d.getLocation());j.setEmploymentType(d.getEmploymentType());j.setJobType(d.getJobType());j.setSkills(d.getSkills());j.setMinExperience(d.getMinExperience());j.setMaxExperience(d.getMaxExperience());j.setMinSalary(d.getMinSalary());j.setMaxSalary(d.getMaxSalary());j.setClosed(d.getClosed());
 }
 @DeleteMapping("/jobs/{id}")
 public void archive(@RequestAttribute User account,@PathVariable Long id){
 Job j=require(jobs.findById(id));allow(admin(account)||owns(account,j.getCompany()));saved.deleteByJobId(id);j.setClosed(true);j.setRemoved(true);
 }
 @PostMapping("/companies/{cid}/reviews")
 public ReviewResponse review(@RequestAttribute User account,@PathVariable Long cid,@RequestBody Review data){
 allow("USER".equals(account.getRole())); Review r=new Review();r.setAuthorId(account.getId());r.setCompany(require(companies.findById(cid)));copy(r,data);return ReviewResponse.from(reviews.save(r));
 }
 private void copy(Review r,Review d){
 check(text(d.getTitle())&&text(d.getDescription())&&d.getRating()>=1&&d.getRating()<=5);
 r.setRating(d.getRating());r.setTitle(d.getTitle());r.setDescription(d.getDescription());r.setPros(d.getPros());r.setCons(d.getCons());r.setReviewerRole(d.getReviewerRole());r.setEmploymentStatus(d.getEmploymentStatus());
 }
 @PutMapping("/companies/{cid}/reviews/{id}")
 public ReviewResponse editReview(@RequestAttribute User account,@PathVariable Long cid,@PathVariable Long id,@RequestBody Review data){
 Review r=require(reviews.findById(id));allow(cid.equals(r.getCompany().getId())&&account.getId().equals(r.getAuthorId()));copy(r,data);return ReviewResponse.from(r);
 }
 @DeleteMapping("/companies/{cid}/reviews/{id}")
 public void deleteReview(@RequestAttribute User account,@PathVariable Long cid,@PathVariable Long id){
 Review r=require(reviews.findById(id));allow(cid.equals(r.getCompany().getId())&&(admin(account)||account.getId().equals(r.getAuthorId())));reviews.delete(r);
 }
}
