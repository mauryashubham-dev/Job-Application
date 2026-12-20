package com.skywins.Job.Application.notification.impl;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.notification.Notice;
import com.skywins.Job.Application.notification.NoticeRepository;
import com.skywins.Job.Application.notification.NoticeService;
import com.skywins.Job.Application.user.User;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@org.springframework.stereotype.Service
@Transactional
@RequiredArgsConstructor
public class NoticeServiceImpl implements NoticeService {
  private final NoticeRepository notices;

  @Override
  public List<Notice> feed(User account) {
    return notices.findByRecipientOrderByIdDesc(account.getId());
  }

  @Override
  public void read(User account, Long id) {
    Notice n = require(notices.findById(id));
    allow(account.getId().equals(n.getRecipient()));
    n.markRead();
  }
}
