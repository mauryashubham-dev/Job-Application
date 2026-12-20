package com.skywins.Job.Application.company.impl;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.company.Company;
import com.skywins.Job.Application.company.CompanyRepository;
import com.skywins.Job.Application.company.CompanyService;
import com.skywins.Job.Application.user.User;
import com.skywins.Job.Application.user.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class CompanyServiceimpl implements CompanyService {
  private final CompanyRepository companyRepository;
  private final UserRepository userRepository;

  private void copyCompanyFields(Company c, Company data) {
    check(text(data.getName()));
    c.setName(data.getName());
    c.setDescription(data.getDescription());
    c.setIndustry(data.getIndustry());
    c.setLocation(data.getLocation());
    c.setLogoUrl(data.getLogoUrl());
  }

  @Override
  public Company createCompany(User account, Company data) {
    allow(admin(account));
    Company c = new Company();
    copyCompanyFields(c, data);
    return companyRepository.save(c);
  }

  @Override
  public void updateCompany(User account, Long id, Company data) {
    Company c = require(companyRepository.findById(id));
    allow(admin(account) || owns(account, c));
    copyCompanyFields(c, data);
  }

  @Override
  public void deleteCompanyById(User account, Long id) {
    allow(admin(account));
    Company c = require(companyRepository.findById(id));
    check(c.getOwnerId() == null && c.getJobs().isEmpty() && c.getReviews().isEmpty());
    companyRepository.delete(c);
  }

  @Override
  public void assignOwner(User account, Long id, Long userId) {
    allow(admin(account));
    Company c = require(companyRepository.findById(id));
    User owner = require(userRepository.findById(userId));
    check(
        "COMPANY".equals(owner.getRole())
            && c.getOwnerId() == null
            && (owner.getCompanyId() == null || owner.getCompanyId().equals(id)));
    c.setOwnerId(userId);
    owner.setCompanyId(id);
  }

  @Override
  public List<Company> getAllCompanies() {
    return companyRepository.findAll();
  }

  @Override
  public Company getCompanyById(Long id) {
    return companyRepository.findById(id).orElse(null);
  }
}
