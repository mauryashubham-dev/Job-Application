package com.skywins.Job.Application.profile;

import com.skywins.Job.Application.user.User;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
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
