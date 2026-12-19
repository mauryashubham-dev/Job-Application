package com.skywins.Job.Application.profile;

import com.skywins.Job.Application.user.User;
import java.io.IOException;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

public interface ProfileService {
  User me(User account);

  void profile(User account, User input);

  List<User> list(User account);

  void disable(User account, Long id, boolean disabled);

  void upload(User account, MultipartFile file) throws IOException;

  ResponseEntity<byte[]> mine(User account) throws IOException;
}
