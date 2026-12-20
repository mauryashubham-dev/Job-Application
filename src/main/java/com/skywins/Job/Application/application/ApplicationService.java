package com.skywins.Job.Application.application;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.application.dto.*;
import com.skywins.Job.Application.company.*;
import com.skywins.Job.Application.job.*;
import com.skywins.Job.Application.notification.*;
import com.skywins.Job.Application.review.*;
import com.skywins.Job.Application.user.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import lombok.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

public interface ApplicationService {
  List<Submission> inbox(User account);

  ResponseEntity<byte[]> attached(User account, Long id) throws IOException;

  Submission apply(User account, Long id, Letter input);

  void decide(User account, Long id, Decision decision);
}
