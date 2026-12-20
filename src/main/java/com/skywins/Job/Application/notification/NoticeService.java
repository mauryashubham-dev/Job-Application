package com.skywins.Job.Application.notification;

import com.skywins.Job.Application.user.User;
import java.util.List;

public interface NoticeService {
  List<Notice> feed(User account);

  void read(User account, Long id);
}
