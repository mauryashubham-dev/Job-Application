package com.skywins.Job.Application.review.impl;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.company.CompanyRepository;
import com.skywins.Job.Application.review.Review;
import com.skywins.Job.Application.review.ReviewRepository;
import com.skywins.Job.Application.review.ReviewService;
import com.skywins.Job.Application.review.dto.ReviewResponse;
import com.skywins.Job.Application.user.User;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class ReviewServiceimpl implements ReviewService {
  private final CompanyRepository companyRepository;
  private final ReviewRepository reviewRepository;

  private void copy(Review r, Review d) {
    check(
        text(d.getTitle()) && text(d.getDescription()) && d.getRating() >= 1 && d.getRating() <= 5);
    r.setRating(d.getRating());
    r.setTitle(d.getTitle());
    r.setDescription(d.getDescription());
    r.setPros(d.getPros());
    r.setCons(d.getCons());
    r.setReviewerRole(d.getReviewerRole());
    r.setEmploymentStatus(d.getEmploymentStatus());
  }

  @Override
  public ReviewResponse addReview(User account, Long companyId, Review data) {
    allow("USER".equals(account.getRole()));
    Review r = new Review();
    r.setAuthorId(account.getId());
    r.setCompany(require(companyRepository.findById(companyId)));
    copy(r, data);
    return ReviewResponse.from(reviewRepository.save(r));
  }

  @Override
  public ReviewResponse updateReview(User account, Long companyId, Long id, Review data) {
    Review r = require(reviewRepository.findById(id));
    allow(companyId.equals(r.getCompany().getId()) && account.getId().equals(r.getAuthorId()));
    copy(r, data);
    return ReviewResponse.from(r);
  }

  @Override
  public void deleteReview(User account, Long companyId, Long id) {
    Review r = require(reviewRepository.findById(id));
    allow(
        companyId.equals(r.getCompany().getId())
            && (admin(account) || account.getId().equals(r.getAuthorId())));
    reviewRepository.delete(r);
  }

  @Override
  public List<Review> getAllReviews() {
    return reviewRepository.findAll();
  }

  @Override
  public List<Review> getAllReviews(Long companyId) {
    List<Review> reviews = reviewRepository.findByCompanyId(companyId);
    return reviews;
  }

  @Override
  public Review getReview(Long companyId, Long reviewId) {
    List<Review> reviews = reviewRepository.findByCompanyId(companyId);
    return reviews.stream()
        .filter(review -> review.getId().equals(reviewId))
        .findFirst()
        .orElse(null);
  }
}
