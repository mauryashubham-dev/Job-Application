package com.skywins.Job.Application.review;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.application.*;
import com.skywins.Job.Application.application.dto.*;
import com.skywins.Job.Application.company.*;
import com.skywins.Job.Application.job.*;
import com.skywins.Job.Application.notification.*;
import com.skywins.Job.Application.review.dto.ReviewResponse;
import com.skywins.Job.Application.user.*;
import java.util.*;
import lombok.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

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
