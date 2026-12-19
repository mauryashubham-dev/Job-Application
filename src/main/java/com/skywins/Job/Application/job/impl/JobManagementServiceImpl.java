package com.skywins.Job.Application.job.impl;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.company.Company;
import com.skywins.Job.Application.company.CompanyRepository;
import com.skywins.Job.Application.job.Job;
import com.skywins.Job.Application.job.JobManagementService;
import com.skywins.Job.Application.job.JobRepository;
import com.skywins.Job.Application.job.dto.JobResponse;
import com.skywins.Job.Application.savedjob.SavedJobRepository;
import com.skywins.Job.Application.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@org.springframework.stereotype.Service
@Transactional
@RequiredArgsConstructor
public class JobManagementServiceImpl implements JobManagementService {
  private final CompanyRepository companies;
  private final JobRepository jobs;
  private final SavedJobRepository saved;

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
  public JobResponse post(User account, Job data) {
    Long id =
        admin(account) && data.getCompany() != null
            ? data.getCompany().getId()
            : account.getCompanyId();
    allow(id != null);
    Company c = require(companies.findById(id));
    allow(admin(account) || owns(account, c));
    Job j = Job.builder().company(c).build();
    copy(j, data);
    return JobResponse.from(jobs.save(j));
  }

  @Override
  public JobResponse change(User account, Long id, Job data) {
    Job j = require(jobs.findById(id));
    allow(admin(account) || owns(account, j.getCompany()));
    copy(j, data);
    return JobResponse.from(j);
  }

  @Override
  public void archive(User account, Long id) {
    Job j = require(jobs.findById(id));
    allow(admin(account) || owns(account, j.getCompany()));
    saved.deleteByJobId(id);
    j.setClosed(true);
    j.setRemoved(true);
  }
}
