package com.skywins.Job.Application.common;

import com.skywins.Job.Application.company.Company;
import com.skywins.Job.Application.user.User;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class Access {
  public static void allow(boolean allowed) {
    if (!allowed) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
  }

  public static void check(boolean valid) {
    if (!valid) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
  }

  public static boolean admin(User u) {
    return "ADMIN".equals(u.getRole());
  }

  public static boolean owns(User u, Company c) {
    return "COMPANY".equals(u.getRole()) && c != null && u.getId().equals(c.getOwnerId());
  }

  public static boolean text(String s) {
    return s != null && !s.isBlank() && s.length() <= 255;
  }

  public static <T> T require(Optional<T> value) {
    return value.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  }

  @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  Map<String, String> conflict() {
    return Map.of("error", "Duplicate entry or record still in use");
  }
}
