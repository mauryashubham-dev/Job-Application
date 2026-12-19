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

public interface ReviewManagementService {
  ReviewResponse review(User account, Long cid, Review data);

  ReviewResponse editReview(User account, Long cid, Long id, Review data);

  void deleteReview(User account, Long cid, Long id);
}
