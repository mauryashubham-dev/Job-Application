package com.skywins.Job.Application.workspace;

import com.skywins.Job.Application.review.dto.ReviewResponse;
import com.skywins.Job.Application.user.User;
import java.util.List;

public interface WorkspaceService {
  record Filters(
      int page,
      int size,
      String search,
      boolean oldest,
      String work,
      String kind,
      String place,
      Integer years,
      Long pay,
      Long company,
      String stage,
      boolean summary) {}

  record Option(Long id, String name) {}

  record CompanyInfo(
      Long id,
      String name,
      String industry,
      String location,
      String description,
      String logoUrl,
      Long openJobCount,
      Long reviewCount,
      Double rating) {
    public CompanyInfo {
      rating = rating == null ? 0.0 : Math.round(rating * 10.0) / 10.0;
    }
  }

  record Summary(
      long active,
      long saved,
      long applications,
      long companies,
      CompanyInfo own,
      List<String> locations,
      List<String> modes,
      List<String> types,
      List<Option> options) {}

  record Result(
      List<?> items,
      long total,
      int page,
      long unread,
      User me,
      Summary summary,
      List<Long> saved,
      List<Long> applied,
      CompanyInfo company,
      ReviewResponse mine) {}

  Result page(User account, String view, Filters filters);
}
