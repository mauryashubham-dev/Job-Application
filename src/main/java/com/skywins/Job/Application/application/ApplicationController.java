package com.skywins.Job.Application.application;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.application.dto.*;
import com.skywins.Job.Application.company.*;
import com.skywins.Job.Application.job.*;
import com.skywins.Job.Application.notification.*;
import com.skywins.Job.Application.review.*;
import com.skywins.Job.Application.user.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import lombok.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class ApplicationController {
  private final ApplicationService service;

  @GetMapping("/applications")
  public List<Submission> inbox(@RequestAttribute User account) {
    return service.inbox(account);
  }

  @GetMapping("/applications/{id}/resume")
  public ResponseEntity<byte[]> attached(@RequestAttribute User account, @PathVariable Long id)
      throws IOException {
    return service.attached(account, id);
  }

  @PostMapping("/jobs/{id}/applications")
  public Submission apply(
      @RequestAttribute User account, @PathVariable Long id, @RequestBody Letter input) {
    return service.apply(account, id, input);
  }

  @PutMapping("/applications/{id}")
  public void decide(
      @RequestAttribute User account, @PathVariable Long id, @RequestBody Decision decision) {
    service.decide(account, id, decision);
  }
}
