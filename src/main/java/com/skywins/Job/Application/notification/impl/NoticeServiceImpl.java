package com.skywins.Job.Application.notification.impl;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.application.*;
import com.skywins.Job.Application.application.dto.*;
import com.skywins.Job.Application.company.*;
import com.skywins.Job.Application.job.*;
import com.skywins.Job.Application.notification.*;
import com.skywins.Job.Application.review.*;
import com.skywins.Job.Application.user.*;
import java.nio.file.*;
import java.util.*;
import lombok.*;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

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
