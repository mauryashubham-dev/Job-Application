package com.skywins.Job.Application.review;

import com.skywins.Job.Application.review.dto.ReviewResponse;
import com.skywins.Job.Application.user.User;

public interface ReviewManagementService {
  ReviewResponse review(User account, Long cid, Review data);

  ReviewResponse editReview(User account, Long cid, Long id, Review data);

  void deleteReview(User account, Long cid, Long id);
}
