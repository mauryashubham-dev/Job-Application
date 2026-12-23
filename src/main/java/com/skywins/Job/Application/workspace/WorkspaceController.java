package com.skywins.Job.Application.workspace;

import com.skywins.Job.Application.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workspace")
@RequiredArgsConstructor
public class WorkspaceController {
  private final WorkspaceService service;

  // The deployed proxy forwards JSON bodies but does not forward query parameters.
  @PostMapping("/{view}")
  public WorkspaceService.Result page(
      @RequestAttribute User account,
      @PathVariable String view,
      @RequestBody WorkspaceService.Filters filters) {
    return service.page(account, view, filters);
  }
}
