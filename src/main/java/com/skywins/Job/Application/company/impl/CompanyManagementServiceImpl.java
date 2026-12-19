package com.skywins.Job.Application.company.impl;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.company.Company;
import com.skywins.Job.Application.company.CompanyManagementService;
import com.skywins.Job.Application.company.CompanyRepository;
import com.skywins.Job.Application.user.User;
import com.skywins.Job.Application.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@org.springframework.stereotype.Service
@Transactional
@RequiredArgsConstructor
public class CompanyManagementServiceImpl implements CompanyManagementService {
  private final CompanyRepository companies;
  private final UserRepository users;

  private void updateCompany(Company c, Company data) {
    check(text(data.getName()));
    c.setName(data.getName());
    c.setDescription(data.getDescription());
    c.setIndustry(data.getIndustry());
    c.setLocation(data.getLocation());
    c.setLogoUrl(data.getLogoUrl());
  }

  @Override
  public Company create(User account, Company data) {
    allow(admin(account));
    Company c = new Company();
    updateCompany(c, data);
    return companies.save(c);
  }

  @Override
  public void edit(User account, Long id, Company data) {
    Company c = require(companies.findById(id));
    allow(admin(account) || owns(account, c));
    updateCompany(c, data);
  }

  @Override
  public void remove(User account, Long id) {
    allow(admin(account));
    Company c = require(companies.findById(id));
    check(c.getOwnerId() == null && c.getJobs().isEmpty() && c.getReviews().isEmpty());
    companies.delete(c);
  }

  @Override
  public void assign(User account, Long id, Long userId) {
    allow(admin(account));
    Company c = require(companies.findById(id));
    User owner = require(users.findById(userId));
    check(
        "COMPANY".equals(owner.getRole())
            && c.getOwnerId() == null
            && (owner.getCompanyId() == null || owner.getCompanyId().equals(id)));
    c.setOwnerId(userId);
    owner.setCompanyId(id);
  }
}
