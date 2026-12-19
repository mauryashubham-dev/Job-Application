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

public interface NoticeService {
  List<Notice> feed(User account);

  void read(User account, Long id);
}
