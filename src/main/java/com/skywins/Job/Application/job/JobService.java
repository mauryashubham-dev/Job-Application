package com.skywins.Job.Application.job;

import com.skywins.Job.Application.job.dto.JobResponse;
import com.skywins.Job.Application.user.User;
import java.util.List;

public interface JobService {
  JobResponse createJob(User account, Job data);

  JobResponse updateJob(User account, Long id, Job data);

  void deleteJobById(User account, Long id);

  List<Job> findAll();

  Job getJobById(Long id);
}
