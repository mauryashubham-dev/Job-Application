package com.skywins.Job.Application.company;

import com.skywins.Job.Application.user.User;
import java.util.List;

public interface CompanyService {
  Company createCompany(User account, Company data);

  void updateCompany(User account, Long id, Company data);

  void deleteCompanyById(User account, Long id);

  void assignOwner(User account, Long id, Long userId);

  List<Company> getAllCompanies();

  Company getCompanyById(Long id);
}
