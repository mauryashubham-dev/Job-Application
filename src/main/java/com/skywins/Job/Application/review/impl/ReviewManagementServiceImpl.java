package com.skywins.Job.Application.review.impl;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.application.*;
import com.skywins.Job.Application.application.dto.*;
import com.skywins.Job.Application.company.*;
import com.skywins.Job.Application.job.*;
import com.skywins.Job.Application.notification.*;
import com.skywins.Job.Application.review.*;
import com.skywins.Job.Application.review.dto.ReviewResponse;
import com.skywins.Job.Application.user.*;
import java.util.*;
import lombok.*;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@org.springframework.stereotype.Service
@Transactional
@RequiredArgsConstructor
public class ReviewManagementServiceImpl implements ReviewManagementService {
  private final CompanyRepository companies;
  private final ReviewRepository reviews;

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
  public ReviewResponse review(User account, Long cid, Review data) {
    allow("USER".equals(account.getRole()));
    Review r = new Review();
    r.setAuthorId(account.getId());
    r.setCompany(require(companies.findById(cid)));
    copy(r, data);
    return ReviewResponse.from(reviews.save(r));
  }

  @Override
  public ReviewResponse editReview(User account, Long cid, Long id, Review data) {
    Review r = require(reviews.findById(id));
    allow(cid.equals(r.getCompany().getId()) && account.getId().equals(r.getAuthorId()));
    copy(r, data);
    return ReviewResponse.from(r);
  }

  @Override
  public void deleteReview(User account, Long cid, Long id) {
    Review r = require(reviews.findById(id));
    allow(
        cid.equals(r.getCompany().getId())
            && (admin(account) || account.getId().equals(r.getAuthorId())));
    reviews.delete(r);
  }
}
