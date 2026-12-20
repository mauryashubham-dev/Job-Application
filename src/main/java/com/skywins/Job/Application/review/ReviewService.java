package com.skywins.Job.Application.review;

import com.skywins.Job.Application.review.dto.ReviewResponse;
import com.skywins.Job.Application.user.User;
import java.util.List;

public interface ReviewService {
  ReviewResponse addReview(User account, Long companyId, Review data);

  ReviewResponse updateReview(User account, Long companyId, Long id, Review data);

  void deleteReview(User account, Long companyId, Long id);

  List<Review> getAllReviews();

  List<Review> getAllReviews(Long companyId);

  Review getReview(Long companyId, Long reviewId);
}
