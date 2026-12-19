package com.skywins.Job.Application.company;

import com.skywins.Job.Application.user.User;

public interface CompanyManagementService {
  Company create(User account, Company data);

  void edit(User account, Long id, Company data);

  void remove(User account, Long id);

  void assign(User account, Long id, Long userId);
}
