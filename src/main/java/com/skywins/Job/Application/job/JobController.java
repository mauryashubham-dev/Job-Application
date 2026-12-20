package com.skywins.Job.Application.job;

import com.skywins.Job.Application.common.ApiResponse;
import com.skywins.Job.Application.job.dto.JobResponse;
import com.skywins.Job.Application.user.User;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api")
public class JobController {
  private JobService jobService;

  public JobController(JobService jobService) {
    this.jobService = jobService;
  }

  @GetMapping("/jobs")
  public ResponseEntity<ApiResponse<List<JobResponse>>> findAll() {
    List<JobResponse> jobs = jobService.findAll().stream().map(JobResponse::from).toList();
    return ResponseEntity.ok(ApiResponse.of(jobs, jobs.size()));
  }

  @GetMapping("/jobs/{id}")
  public ResponseEntity<JobResponse> getJobById(@PathVariable Long id) {
    Job job = jobService.getJobById(id);

    if (job != null) return new ResponseEntity<>(JobResponse.from(job), HttpStatus.OK);
    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
  }

  @PostMapping("/jobs")
  public JobResponse createJob(@RequestAttribute User account, @RequestBody Job data) {
    return jobService.createJob(account, data);
  }

  @PutMapping("/jobs/{id}")
  public JobResponse updateJob(
      @RequestAttribute User account, @PathVariable Long id, @RequestBody Job data) {
    return jobService.updateJob(account, id, data);
  }

  @DeleteMapping("/jobs/{id}")
  public void deleteJobById(@RequestAttribute User account, @PathVariable Long id) {
    jobService.deleteJobById(account, id);
  }
}
