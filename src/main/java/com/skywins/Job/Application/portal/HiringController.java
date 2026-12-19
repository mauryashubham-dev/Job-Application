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

import java.nio.file.*;
import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;
@RestController @RequiredArgsConstructor @Transactional @RequestMapping("/api")
public class HiringController {
 private final UserRepository users;
 private final JobRepository jobs;
 private final CompanyRepository companies;
 private final Submissions applications;
 private final Notices notices;
 @Value("${portal.resumes:.portal-resumes}") private Path directory;

 @GetMapping("/me")
 public User me(@RequestAttribute User account){return account;}
 @PutMapping("/me")
 public void profile(@RequestAttribute User account,@RequestBody User input){
 check(text(input.getName()));account.setName(input.getName());account.setSkills(input.getSkills());account.setExperience(input.getExperience());users.save(account);
 }
 @GetMapping("/users")
 public List<User> list(@RequestAttribute User account){allow(admin(account));return users.findAll();}
 @PutMapping("/users/{id}/disabled")
 public void disable(@RequestAttribute User account,@PathVariable Long id,@RequestBody boolean disabled){
 allow(admin(account));User target=require(users.findById(id));allow(!admin(target));target.setDisabled(disabled);
 }
 @PostMapping("/resume")
 public void upload(@RequestAttribute User account,@RequestParam MultipartFile file) throws IOException{
 allow("USER".equals(account.getRole()));check(file.getSize()<=3145728 && file.getSize()>5);
 byte[] bytes=file.getBytes();
 check(new String(bytes,0,5,java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF-"));
 Files.createDirectories(directory);
 String key=UUID.randomUUID()+".pdf";
 Files.write(directory.resolve(key),bytes,StandardOpenOption.CREATE_NEW);
 account.setResumeKey(key);users.save(account);
 }
 private ResponseEntity<byte[]> pdf(String key) throws IOException {
 if(key==null|| !Files.isRegularFile(directory.resolve(key)))throw new ResponseStatusException(HttpStatus.NOT_FOUND);
 return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).cacheControl(CacheControl.noStore())
 .header("Content-Disposition","attachment; filename=resume.pdf").body(Files.readAllBytes(directory.resolve(key)));
 }
 @GetMapping("/resume")
 public ResponseEntity<byte[]> mine(@RequestAttribute User account)throws IOException{return pdf(account.getResumeKey());}
 private Company employer(User account){
 allow("COMPANY".equals(account.getRole())&&account.getCompanyId()!=null);
 Company c=require(companies.findById(account.getCompanyId()));allow(owns(account,c));return c;
 }
 @GetMapping("/applications")
 public List<Submission> inbox(@RequestAttribute User account){
 if("USER".equals(account.getRole()))return applications.findByCandidateIdOrderByIdDesc(account.getId());
 return applications.findByCompanyIdOrderByIdDesc(employer(account).getId());
 }
 @GetMapping("/applications/{id}/resume")
 public ResponseEntity<byte[]> attached(@RequestAttribute User account,@PathVariable Long id)throws IOException{
 Submission s=require(applications.findById(id));
 allow(account.getId().equals(s.getCandidateId())||employer(account).getId().equals(s.getCompanyId()));return pdf(s.getResumeKey());
 }
 record Letter(String letter){}
 @PostMapping("/jobs/{id}/applications")
 public Submission apply(@RequestAttribute User account,@PathVariable Long id,@RequestBody Letter input){
 allow("USER".equals(account.getRole()));Job j=require(jobs.findById(id));
 check(!Boolean.TRUE.equals(j.getClosed())&&j.getCompany()!=null&&account.getResumeKey()!=null&&(input.letter()==null||input.letter().length()<=2000));
 Company c=j.getCompany();
 Submission s=new Submission();s.setCompanyId(c.getId());s.setCompanyName(c.getName());s.setJobId(id);s.setTitle(j.getTitle());s.setCandidateId(account.getId());s.setName(account.getName());s.setEmail(account.getEmail());s.setSkills(account.getSkills());s.setExperience(account.getExperience());s.setResumeKey(account.getResumeKey());s.setLetter(input.letter());
 if(c.getOwnerId()!=null)notices.save(new Notice(c.getOwnerId(),"New application for "+j.getTitle()));
 return applications.save(s);
 }
 record Decision(Submission.Stage status){}
 @PutMapping("/applications/{id}")
 public void decide(@RequestAttribute User account,@PathVariable Long id,@RequestBody Decision decision){
 Submission s=require(applications.findById(id));allow(employer(account).getId().equals(s.getCompanyId()));check(s.canMove(decision.status()));
 s.setStatus(decision.status());notices.save(new Notice(s.getCandidateId(),s.getTitle()+" · "+s.getStatus().name().replace('_',' ')));
 }
 @GetMapping("/notifications")
 public List<Notice> feed(@RequestAttribute User account){return notices.findByRecipientOrderByIdDesc(account.getId());}
 @PutMapping("/notifications/{id}")
 public void read(@RequestAttribute User account,@PathVariable Long id){
 Notice n=require(notices.findById(id));allow(account.getId().equals(n.getRecipient()));n.markRead();
 }
}
