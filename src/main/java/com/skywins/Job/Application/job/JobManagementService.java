package com.skywins.Job.Application.job;

import com.skywins.Job.Application.job.dto.JobResponse;
import com.skywins.Job.Application.user.User;

public interface JobManagementService {
  JobResponse post(User account, Job data);

  JobResponse change(User account, Long id, Job data);

  void archive(User account, Long id);
}
