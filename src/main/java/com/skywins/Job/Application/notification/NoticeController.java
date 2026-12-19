package com.skywins.Job.Application.notification;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.application.*;
import com.skywins.Job.Application.application.dto.*;
import com.skywins.Job.Application.company.*;
import com.skywins.Job.Application.job.*;
import com.skywins.Job.Application.review.*;
import com.skywins.Job.Application.user.*;
import java.nio.file.*;
import java.util.*;
import lombok.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class NoticeController {
  private final NoticeService service;

  @GetMapping("/notifications")
  public List<Notice> feed(@RequestAttribute User account) {
    return service.feed(account);
  }

  @PutMapping("/notifications/{id}")
  public void read(@RequestAttribute User account, @PathVariable Long id) {
    service.read(account, id);
  }
}
