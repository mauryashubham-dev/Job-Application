package com.skywins.Job.Application.company;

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
public class CompanyManagementController {
  private final CompanyManagementService service;

  @PostMapping("/companies")
  public Company create(@RequestAttribute User account, @RequestBody Company data) {
    return service.create(account, data);
  }

  @PutMapping("/companies/{id}")
  public void edit(
      @RequestAttribute User account, @PathVariable Long id, @RequestBody Company data) {
    service.edit(account, id, data);
  }

  @DeleteMapping("/companies/{id}")
  public void remove(@RequestAttribute User account, @PathVariable Long id) {
    service.remove(account, id);
  }

  @PutMapping("/companies/{id}/owner/{userId}")
  public void assign(
      @RequestAttribute User account, @PathVariable Long id, @PathVariable Long userId) {
    service.assign(account, id, userId);
  }
}
