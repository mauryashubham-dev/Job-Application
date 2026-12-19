package com.skywins.Job.Application.notification;

import com.skywins.Job.Application.user.User;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
