package com.skywins.Job.Application.company;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.application.*;
import com.skywins.Job.Application.application.dto.*;
import com.skywins.Job.Application.job.*;
import com.skywins.Job.Application.notification.*;
import com.skywins.Job.Application.review.*;
import com.skywins.Job.Application.user.*;
import java.util.*;
import lombok.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

public interface CompanyManagementService {
  Company create(User account, Company data);

  void edit(User account, Long id, Company data);

  void remove(User account, Long id);

  void assign(User account, Long id, Long userId);
}
