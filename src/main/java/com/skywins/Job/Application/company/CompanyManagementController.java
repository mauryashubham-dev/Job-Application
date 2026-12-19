package com.skywins.Job.Application.company;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.application.*;
import com.skywins.Job.Application.application.dto.*;
import com.skywins.Job.Application.job.*;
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
