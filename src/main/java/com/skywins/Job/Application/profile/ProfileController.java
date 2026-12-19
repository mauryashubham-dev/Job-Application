package com.skywins.Job.Application.profile;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.application.*;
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
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class ProfileController {
  private final ProfileService service;

  @GetMapping("/me")
  public User me(@RequestAttribute User account) {
    return service.me(account);
  }

  @PutMapping("/me")
  public void profile(@RequestAttribute User account, @RequestBody User input) {
    service.profile(account, input);
  }

  @GetMapping("/users")
  public List<User> list(@RequestAttribute User account) {
    return service.list(account);
  }

  @PutMapping("/users/{id}/disabled")
  public void disable(
      @RequestAttribute User account, @PathVariable Long id, @RequestBody boolean disabled) {
    service.disable(account, id, disabled);
  }

  @PostMapping("/resume")
  public void upload(@RequestAttribute User account, @RequestParam MultipartFile file)
      throws IOException {
    service.upload(account, file);
  }

  @GetMapping("/resume")
  public ResponseEntity<byte[]> mine(@RequestAttribute User account) throws IOException {
    return service.mine(account);
  }
}
