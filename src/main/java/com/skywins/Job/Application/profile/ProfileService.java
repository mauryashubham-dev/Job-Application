package com.skywins.Job.Application.profile;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.application.*;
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
import org.springframework.web.multipart.MultipartFile;

public interface ProfileService {
  User me(User account);

  void profile(User account, User input);

  List<User> list(User account);

  void disable(User account, Long id, boolean disabled);

  void upload(User account, MultipartFile file) throws IOException;

  ResponseEntity<byte[]> mine(User account) throws IOException;
}
