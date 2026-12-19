package com.skywins.Job.Application.review;

import com.skywins.Job.Application.review.dto.ReviewResponse;
import com.skywins.Job.Application.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class ReviewManagementController {
  private final ReviewManagementService service;

  @PostMapping("/companies/{cid}/reviews")
  public ReviewResponse review(
      @RequestAttribute User account, @PathVariable Long cid, @RequestBody Review data) {
    return service.review(account, cid, data);
  }

  @PutMapping("/companies/{cid}/reviews/{id}")
  public ReviewResponse editReview(
      @RequestAttribute User account,
      @PathVariable Long cid,
      @PathVariable Long id,
      @RequestBody Review data) {
    return service.editReview(account, cid, id, data);
  }

  @DeleteMapping("/companies/{cid}/reviews/{id}")
  public void deleteReview(
      @RequestAttribute User account, @PathVariable Long cid, @PathVariable Long id) {
    service.deleteReview(account, cid, id);
  }
}
