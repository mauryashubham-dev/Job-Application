package com.skywins.Job.Application.user.impl;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.auth.AuthResponse;
import com.skywins.Job.Application.auth.LoginRequest;
import com.skywins.Job.Application.auth.SignupRequest;
import com.skywins.Job.Application.company.*;
import com.skywins.Job.Application.security.JwtUtil;
import com.skywins.Job.Application.user.User;
import com.skywins.Job.Application.user.UserRepository;
import com.skywins.Job.Application.user.UserService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserServiceImpl implements UserService {

  private final CompanyRepository companies;
  private final UserRepository userRepository;
  private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

  public UserServiceImpl(UserRepository userRepository, CompanyRepository companies) {
    this.companies = companies;
    this.userRepository = userRepository;
  }

  @Transactional
  public AuthResponse signup(SignupRequest req) {
    if (req.getName() == null
        || req.getName().isBlank()
        || req.getName().length() > 100
        || req.getEmail() == null
        || !req.getEmail().matches("[^ @]+@[^ @]+[.][^ @]+")
        || req.getPassword() == null
        || req.getPassword().length() < 8
        || req.getPassword().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
      throw new IllegalArgumentException("Provide a name, valid email and password of 8–72 bytes");
    if (req.getRole() != null && !java.util.Set.of("COMPANY", "USER").contains(req.getRole())
        || req.getCompanyId() != null) throw new IllegalArgumentException("Invalid account type");
    req.setEmail(req.getEmail().toLowerCase());
    if (userRepository.findByEmail(req.getEmail()).isPresent()) {
      throw new IllegalArgumentException("Email already exists");
    }

    User user = new User();
    user.setName(req.getName());
    user.setEmail(req.getEmail().toLowerCase());
    user.setRole(req.getRole() == null ? "USER" : req.getRole());

    user.setPassword(encoder.encode(req.getPassword()));

    User savedUser = userRepository.save(user);

    if ("COMPANY".equals(savedUser.getRole())) {
      Company c = new Company();
      c.setOwnerId(savedUser.getId());
      c.setName(savedUser.getName());
      savedUser.setCompanyId(companies.save(c).getId());
    }
    String token =
        JwtUtil.generateToken(savedUser.getId(), savedUser.getEmail(), savedUser.getRole());

    return new AuthResponse("User created", token, savedUser.getId(), savedUser.getRole());
  }

  public AuthResponse login(LoginRequest req) {
    if (req.getEmail() == null || req.getPassword() == null)
      throw new IllegalArgumentException("Invalid credentials");

    User user =
        userRepository
            .findByEmail(req.getEmail().toLowerCase())
            .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

    if (Boolean.TRUE.equals(user.getDisabled())
        || ("ADMIN".equals(user.getRole()) && !Boolean.TRUE.equals(user.getAdminApproved()))
        || !encoder.matches(req.getPassword(), user.getPassword())) {
      throw new IllegalArgumentException("Invalid credentials");
    }

    String token = JwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole());

    return new AuthResponse("Login successful", token, user.getId(), user.getRole());
  }

  @Value("${portal.resumes:.portal-resumes}")
  private Path directory;

  private ResponseEntity<byte[]> pdf(String key) throws IOException {
    if (key == null || !Files.isRegularFile(directory.resolve(key)))
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    return ResponseEntity.ok()
        .contentType(MediaType.APPLICATION_PDF)
        .cacheControl(CacheControl.noStore())
        .header("Content-Disposition", "attachment; filename=resume.pdf")
        .body(Files.readAllBytes(directory.resolve(key)));
  }

  @Override
  @Transactional
  public User getProfile(User account) {
    return account;
  }

  @Override
  @Transactional
  public void updateProfile(User account, User input) {
    check(text(input.getName()));
    account = require(userRepository.findById(account.getId()));
    account.setName(input.getName());
    account.setSkills(input.getSkills());
    account.setExperience(input.getExperience());
    userRepository.save(account);
  }

  @Override
  @Transactional
  public List<User> getAllUsers(User account) {
    allow(admin(account));
    return userRepository.findAll();
  }

  @Override
  @Transactional
  public void setDisabled(User account, Long id, boolean disabled) {
    allow(admin(account));
    User target = require(userRepository.findById(id));
    allow(!admin(target));
    target.setDisabled(disabled);
  }

  @Override
  @Transactional
  public void uploadResume(User account, MultipartFile file) throws IOException {
    allow("USER".equals(account.getRole()));
    check(file.getSize() <= 3145728 && file.getSize() > 5);
    byte[] bytes = file.getBytes();
    check(new String(bytes, 0, 5, java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF-"));
    Files.createDirectories(directory);
    String key = UUID.randomUUID() + ".pdf";
    Files.write(directory.resolve(key), bytes, StandardOpenOption.CREATE_NEW);
    account = require(userRepository.findById(account.getId()));
    account.setResumeKey(key);
    userRepository.save(account);
  }

  @Override
  @Transactional
  public ResponseEntity<byte[]> downloadResume(User account) throws IOException {
    return pdf(account.getResumeKey());
  }
}
