package com.skywins.Job.Application.application.impl;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.application.ApplicationService;
import com.skywins.Job.Application.application.Submission;
import com.skywins.Job.Application.application.SubmissionRepository;
import com.skywins.Job.Application.application.dto.Decision;
import com.skywins.Job.Application.application.dto.Letter;
import com.skywins.Job.Application.company.Company;
import com.skywins.Job.Application.company.CompanyRepository;
import com.skywins.Job.Application.job.Job;
import com.skywins.Job.Application.job.JobRepository;
import com.skywins.Job.Application.notification.Notice;
import com.skywins.Job.Application.notification.NoticeRepository;
import com.skywins.Job.Application.user.User;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@org.springframework.stereotype.Service
@Transactional
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {
  private final JobRepository jobs;
  private final CompanyRepository companies;
  private final SubmissionRepository applications;
  private final NoticeRepository notices;

  @Value("${portal.resumes:.portal-resumes}")
  private Path directory;

  private ResponseEntity<byte[]> pdf(String key) throws IOException {
    if (key == null || !Files.isRegularFile(directory.resolve(key)))
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    return ResponseEntity.ok()
        .contentType(MediaType.APPLICATION_PDF)
        .cacheControl(CacheControl.noStore())
        .header("Content-Disposition", "attachment; filename=resume.pdf")
        .body(Files.readAllBytes(directory.resolve(key)));
  }

  private Company employer(User account) {
    allow("COMPANY".equals(account.getRole()) && account.getCompanyId() != null);
    Company c = require(companies.findById(account.getCompanyId()));
    allow(owns(account, c));
    return c;
  }

  @Override
  public List<Submission> inbox(User account) {
    if ("USER".equals(account.getRole()))
      return applications.findByCandidateIdOrderByIdDesc(account.getId());
    return applications.findByCompanyIdOrderByIdDesc(employer(account).getId());
  }

  @Override
  public ResponseEntity<byte[]> attached(User account, Long id) throws IOException {
    Submission s = require(applications.findById(id));
    allow(
        account.getId().equals(s.getCandidateId())
            || employer(account).getId().equals(s.getCompanyId()));
    return pdf(s.getResumeKey());
  }

  @Override
  public Submission apply(User account, Long id, Letter input) {
    allow("USER".equals(account.getRole()));
    Job j = require(jobs.findById(id));
    check(
        !Boolean.TRUE.equals(j.getClosed())
            && j.getCompany() != null
            && account.getResumeKey() != null
            && (input.letter() == null || input.letter().length() <= 2000));
    Company c = j.getCompany();
    Submission s = new Submission();
    s.setCompanyId(c.getId());
    s.setCompanyName(c.getName());
    s.setJobId(id);
    s.setTitle(j.getTitle());
    s.setCandidateId(account.getId());
    s.setName(account.getName());
    s.setEmail(account.getEmail());
    s.setSkills(account.getSkills());
    s.setExperience(account.getExperience());
    s.setResumeKey(account.getResumeKey());
    s.setLetter(input.letter());
    if (c.getOwnerId() != null)
      notices.save(new Notice(c.getOwnerId(), "New application for " + j.getTitle()));
    return applications.save(s);
  }

  @Override
  public void decide(User account, Long id, Decision decision) {
    Submission s = require(applications.findById(id));
    allow(employer(account).getId().equals(s.getCompanyId()));
    check(s.canMove(decision.status()));
    s.setStatus(decision.status());
    notices.save(
        new Notice(
            s.getCandidateId(), s.getTitle() + " · " + s.getStatus().name().replace('_', ' ')));
  }
}
