package com.skywins.Job.Application.job;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.application.*;
import com.skywins.Job.Application.application.dto.*;
import com.skywins.Job.Application.company.*;
import com.skywins.Job.Application.job.dto.JobResponse;
import com.skywins.Job.Application.notification.*;
import com.skywins.Job.Application.review.*;
import com.skywins.Job.Application.user.*;
import java.util.*;
import lombok.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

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
