package com.skywins.Job.Application.job.impl;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.company.Company;
import com.skywins.Job.Application.company.CompanyRepository;
import com.skywins.Job.Application.job.Job;
import com.skywins.Job.Application.job.JobRepository;
import com.skywins.Job.Application.job.JobService;
import com.skywins.Job.Application.job.dto.JobResponse;
import com.skywins.Job.Application.savedjob.SavedJobRepository;
import com.skywins.Job.Application.user.User;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class JobServiceimpl implements JobService {
  private final CompanyRepository companyRepository;
  private final JobRepository jobRepository;
  private final SavedJobRepository savedJobRepository;

  private void copy(Job j, Job d) {
    check(text(d.getTitle()) && text(d.getLocation()) && text(d.getDescription()));
    if (d.getMinSalary() != null && d.getMaxSalary() != null) {
      check(d.getMinSalary().matches("[0-9]{1,9}") && d.getMaxSalary().matches("[0-9]{1,9}"));
      check(Integer.parseInt(d.getMinSalary()) <= Integer.parseInt(d.getMaxSalary()));
    }
    if (d.getMinExperience() != null && d.getMaxExperience() != null)
      check(d.getMinExperience() >= 0 && d.getMaxExperience() >= d.getMinExperience());
    j.setTitle(d.getTitle());
    j.setDescription(d.getDescription());
    j.setLocation(d.getLocation());
    j.setEmploymentType(d.getEmploymentType());
    j.setJobType(d.getJobType());
    j.setSkills(d.getSkills());
    j.setMinExperience(d.getMinExperience());
    j.setMaxExperience(d.getMaxExperience());
    j.setMinSalary(d.getMinSalary());
    j.setMaxSalary(d.getMaxSalary());
    j.setClosed(d.getClosed());
  }

  @Override
  public JobResponse createJob(User account, Job data) {
    Long id =
        admin(account) && data.getCompany() != null
            ? data.getCompany().getId()
            : account.getCompanyId();
    allow(id != null);
    Company c = require(companyRepository.findById(id));
    allow(admin(account) || owns(account, c));
    Job j = Job.builder().company(c).build();
    copy(j, data);
    return JobResponse.from(jobRepository.save(j));
  }

  @Override
  public JobResponse updateJob(User account, Long id, Job data) {
    Job j = require(jobRepository.findById(id));
    allow(admin(account) || owns(account, j.getCompany()));
    copy(j, data);
    return JobResponse.from(j);
  }

  @Override
  public void deleteJobById(User account, Long id) {
    Job j = require(jobRepository.findById(id));
    allow(admin(account) || owns(account, j.getCompany()));
    savedJobRepository.deleteByJobId(id);
    j.setClosed(true);
    j.setRemoved(true);
  }

  @Override
  public List<Job> findAll() {

    return jobRepository.findAll();
  }

  @Override
  public Job getJobById(Long id) {
    return jobRepository.findById(id).orElse(null);
  }
}
