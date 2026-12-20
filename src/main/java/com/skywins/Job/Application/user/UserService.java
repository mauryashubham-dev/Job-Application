package com.skywins.Job.Application.user;

import com.skywins.Job.Application.auth.AuthResponse;
import com.skywins.Job.Application.auth.LoginRequest;
import com.skywins.Job.Application.auth.SignupRequest;
import java.io.IOException;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {

  AuthResponse signup(SignupRequest req);

  AuthResponse login(LoginRequest req);

  User getProfile(User account);

  void updateProfile(User account, User input);

  List<User> getAllUsers(User account);

  void setDisabled(User account, Long id, boolean disabled);

  void uploadResume(User account, MultipartFile file) throws IOException;

  ResponseEntity<byte[]> downloadResume(User account) throws IOException;
}
