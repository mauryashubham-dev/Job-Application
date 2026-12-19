package com.skywins.Job.Application.job;

import com.skywins.Job.Application.job.dto.JobResponse;
import com.skywins.Job.Application.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class JobManagementController {
  private final JobManagementService service;

  @PostMapping("/jobs")
  public JobResponse post(@RequestAttribute User account, @RequestBody Job data) {
    return service.post(account, data);
  }

  @PutMapping("/jobs/{id}")
  public JobResponse change(
      @RequestAttribute User account, @PathVariable Long id, @RequestBody Job data) {
    return service.change(account, id, data);
  }

  @DeleteMapping("/jobs/{id}")
  public void archive(@RequestAttribute User account, @PathVariable Long id) {
    service.archive(account, id);
  }
}
