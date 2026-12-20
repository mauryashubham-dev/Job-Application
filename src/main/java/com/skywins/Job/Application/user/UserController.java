package com.skywins.Job.Application.user;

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
public class UserController {
  private final UserService userService;

  @GetMapping("/me")
  public User getProfile(@RequestAttribute User account) {
    return userService.getProfile(account);
  }

  @PutMapping("/me")
  public void updateProfile(@RequestAttribute User account, @RequestBody User input) {
    userService.updateProfile(account, input);
  }

  @GetMapping("/users")
  public List<User> getAllUsers(@RequestAttribute User account) {
    return userService.getAllUsers(account);
  }

  @PutMapping("/users/{id}/disabled")
  public void setDisabled(
      @RequestAttribute User account, @PathVariable Long id, @RequestBody boolean disabled) {
    userService.setDisabled(account, id, disabled);
  }

  @PostMapping("/resume")
  public void uploadResume(@RequestAttribute User account, @RequestParam MultipartFile file)
      throws IOException {
    userService.uploadResume(account, file);
  }

  @GetMapping("/resume")
  public ResponseEntity<byte[]> downloadResume(@RequestAttribute User account) throws IOException {
    return userService.downloadResume(account);
  }
}
