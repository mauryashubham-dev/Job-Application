package com.skywins.Job.Application.profile.impl;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.application.*;
import com.skywins.Job.Application.application.dto.*;
import com.skywins.Job.Application.company.*;
import com.skywins.Job.Application.job.*;
import com.skywins.Job.Application.notification.*;
import com.skywins.Job.Application.profile.*;
import com.skywins.Job.Application.review.*;
import com.skywins.Job.Application.user.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import lombok.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@org.springframework.stereotype.Service
@Transactional
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {
  private final UserRepository users;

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
  public User me(User account) {
    return account;
  }

  @Override
  public void profile(User account, User input) {
    check(text(input.getName()));
    account = require(users.findById(account.getId()));
    account.setName(input.getName());
    account.setSkills(input.getSkills());
    account.setExperience(input.getExperience());
    users.save(account);
  }

  @Override
  public List<User> list(User account) {
    allow(admin(account));
    return users.findAll();
  }

  @Override
  public void disable(User account, Long id, boolean disabled) {
    allow(admin(account));
    User target = require(users.findById(id));
    allow(!admin(target));
    target.setDisabled(disabled);
  }

  @Override
  public void upload(User account, MultipartFile file) throws IOException {
    allow("USER".equals(account.getRole()));
    check(file.getSize() <= 3145728 && file.getSize() > 5);
    byte[] bytes = file.getBytes();
    check(new String(bytes, 0, 5, java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF-"));
    Files.createDirectories(directory);
    String key = UUID.randomUUID() + ".pdf";
    Files.write(directory.resolve(key), bytes, StandardOpenOption.CREATE_NEW);
    account = require(users.findById(account.getId()));
    account.setResumeKey(key);
    users.save(account);
  }

  @Override
  public ResponseEntity<byte[]> mine(User account) throws IOException {
    return pdf(account.getResumeKey());
  }
}
