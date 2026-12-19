package com.skywins.Job.Application.user.impl;

import com.skywins.Job.Application.auth.AuthResponse;
import com.skywins.Job.Application.auth.LoginRequest;
import com.skywins.Job.Application.auth.SignupRequest;
import com.skywins.Job.Application.company.*;
import com.skywins.Job.Application.security.JwtUtil;
import com.skywins.Job.Application.user.User;
import com.skywins.Job.Application.user.UserRepository;
import com.skywins.Job.Application.user.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}
