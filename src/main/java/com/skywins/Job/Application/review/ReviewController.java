package com.skywins.Job.Application.review;

import com.skywins.Job.Application.common.ApiResponse;
import com.skywins.Job.Application.review.dto.ReviewResponse;
import com.skywins.Job.Application.user.User;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/companies/{companyId}")
public class ReviewController {
  private ReviewService reviewService;

  public ReviewController(ReviewService reviewService) {
    this.reviewService = reviewService;
  }

  @GetMapping("/reviews")
  public ResponseEntity<ApiResponse<List<ReviewResponse>>> getAllReview(
      @PathVariable Long companyId) {
    List<ReviewResponse> reviews =
        reviewService.getAllReviews(companyId).stream().map(ReviewResponse::from).toList();
    return new ResponseEntity<>(ApiResponse.of(reviews, reviews.size()), HttpStatus.OK);
  }

  @GetMapping("/reviews/{reviewId}")
  public ResponseEntity<ReviewResponse> getReview(
      @PathVariable Long companyId, @PathVariable Long reviewId) {
    Review review = reviewService.getReview(companyId, reviewId);
    if (review == null) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return new ResponseEntity<>(ReviewResponse.from(review), HttpStatus.OK);
  }

  @PostMapping("/reviews")
  public ReviewResponse addReview(
      @RequestAttribute User account, @PathVariable Long companyId, @RequestBody Review data) {
    return reviewService.addReview(account, companyId, data);
  }

  @PutMapping("/reviews/{id}")
  public ReviewResponse updateReview(
      @RequestAttribute User account,
      @PathVariable Long companyId,
      @PathVariable Long id,
      @RequestBody Review data) {
    return reviewService.updateReview(account, companyId, id, data);
  }

  @DeleteMapping("/reviews/{id}")
  public void deleteReview(
      @RequestAttribute User account, @PathVariable Long companyId, @PathVariable Long id) {
    reviewService.deleteReview(account, companyId, id);
  }
}
