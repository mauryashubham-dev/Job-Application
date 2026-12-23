package com.skywins.Job.Application.workspace.impl;

import static com.skywins.Job.Application.common.Access.*;

import com.skywins.Job.Application.application.Submission;
import com.skywins.Job.Application.company.CompanyRepository;
import com.skywins.Job.Application.job.Job;
import com.skywins.Job.Application.job.dto.JobResponse;
import com.skywins.Job.Application.notification.Notice;
import com.skywins.Job.Application.review.Review;
import com.skywins.Job.Application.review.dto.ReviewResponse;
import com.skywins.Job.Application.user.User;
import com.skywins.Job.Application.workspace.WorkspaceService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class WorkspaceServiceImpl implements WorkspaceService {
  private final EntityManager em;
  private final CompanyRepository companies;
  private static final String OPEN = " and coalesce(j.closed,false)=false";
  private static final String SAVED =
      " and exists (select s.id from SavedJob s where s.job=j and s.user.id=:uid)";
  // Aggregate only the companies on this page without initializing either collection.
  private static final String COMPANY =
      """
      select c.id,c.name,c.industry,c.location,c.description,c.logoUrl,
      (select count(j) from Job j where j.company=c and coalesce(j.closed,false)=false),
      (select count(r) from Review r where r.company=c),
      (select avg(r.rating) from Review r where r.company=c)
      """;

  private <T> TypedQuery<T> query(String hql, Class<T> type, Map<String, Object> params) {
    var q = em.createQuery(hql, type);
    q.getParameters().forEach(p -> q.setParameter(p.getName(), params.get(p.getName())));
    return q;
  }

  private long count(String from, Map<String, Object> params) {
    return query("select count(*) " + from, Long.class, params).getSingleResult();
  }

  private CompanyInfo company(Long id) {
    return query(COMPANY + " from Company c where c.id=:id", CompanyInfo.class, Map.of("id", id))
        .getResultStream()
        .findFirst()
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  }

  private List<String> options(String field, String scope, Map<String, Object> params) {
    return query(
            "select distinct j."
                + field
                + scope
                + " and j."
                + field
                + " is not null order by j."
                + field,
            String.class,
            params)
        .getResultList();
  }

  private Summary summary(User u, String scope, Map<String, Object> params, boolean dashboard) {
    boolean candidate = "USER".equals(u.getRole());
    String applications = candidate ? "a.candidateId=:uid" : "a.companyId=:own";
    // A single round trip for the four dashboard counts, independent of search and page.
    var totals =
        query(
                "select (select count(*) "
                    + scope
                    + OPEN
                    + "), "
                    + (candidate ? "(select count(*) from Job j where 1=1" + SAVED + ")" : "0L")
                    + ", (select count(*) from Submission a where "
                    + applications
                    + "), "
                    + "(select count(*) from Company)",
                Object[].class,
                params)
            .getSingleResult();
    return new Summary(
        (Long) totals[0],
        (Long) totals[1],
        (Long) totals[2],
        (Long) totals[3],
        dashboard && params.get("own") != null ? company(u.getCompanyId()) : null,
        options("location", scope, params),
        options("jobType", scope, params),
        options("employmentType", scope, params),
        query(
                "select distinct c.id,c.name"
                    + scope
                    + " and c.id is not null order by c.name,c.id",
                Option.class,
                params)
            .getResultList());
  }

  private static boolean present(String value) {
    return value != null && !value.isBlank();
  }

  private String jobFilters(Filters f, Map<String, Object> args) {
    String where = "";
    if (f.company() != null) where += " and c.id=:company";
    if (present(f.work())) {
      where += " and j.jobType=:work";
      args.put("work", f.work());
    }
    if (present(f.place())) {
      where += " and j.location=:place";
      args.put("place", f.place());
    }
    if (present(f.kind())) {
      where += " and j.employmentType=:kind";
      args.put("kind", f.kind());
    }
    if (f.years() != null) {
      where +=
          " and coalesce(j.minExperience,0)<=:years and (j.maxExperience is null or j.maxExperience>=:years)";
      args.put("years", f.years());
    }
    if (f.pay() != null) {
      where += " and cast(coalesce(nullif(j.maxSalary,''),j.minSalary) as long)>=:pay";
      args.put("pay", f.pay());
    }
    return where;
  }

  @Override
  public Result page(User u, String view, Filters f) {
    check(f.page() >= 0 && List.of(10, 20, 50, 100).contains(f.size()));
    check(f.search() == null || f.search().length() <= 255);
    var args = new HashMap<String, Object>();
    args.put("uid", u.getId());
    args.put("company", f.company());
    args.put("term", f.search() == null ? "" : f.search().trim().toLowerCase(Locale.ROOT));
    boolean candidate = "USER".equals(u.getRole());
    boolean employer = "COMPANY".equals(u.getRole());
    if (employer
        && Set.of("jobs", "dashboard", "reviews", "applications").contains(view)
        && u.getCompanyId() != null
        && companies.findById(u.getCompanyId()).filter(c -> owns(u, c)).isPresent())
      args.put("own", u.getCompanyId());
    long unread =
        (view.equals("openings") || view.equals("feedback"))
            ? 0
            : count("from Notice n where n.recipient=:uid and n.seen=false", args);
    if (view.equals("profile"))
      return new Result(List.of(), 0, 0, unread, u, null, List.of(), List.of(), null, null);
    boolean drawer = view.equals("openings") || view.equals("feedback");
    if (drawer) check(f.company() != null);
    check((f.years() == null || f.years() >= 0) && (f.pay() == null || f.pay() >= 0));
    String from, select, order, search;
    Class<?> type;
    Summary metrics = null;
    switch (view) {
      case "jobs", "saved", "dashboard", "openings" -> {
        from = " from Job j left join j.company c where 1=1";
        if (view.equals("saved")) {
          allow(candidate);
          from += SAVED;
        } else if (view.equals("dashboard")) {
          allow(employer);
          from += " and c.id=:own";
        } else if (drawer) from += OPEN;
        else if (!admin(u)) from += " and (coalesce(j.closed,false)=false or c.id=:own)";
        if (f.summary() && !drawer) metrics = summary(u, from, args, view.equals("dashboard"));
        from += jobFilters(f, args);
        search =
            "locate(:term,lower(j.title))>0 or locate(:term,lower(j.location))>0 or locate(:term,lower(c.name))>0 or exists (select 1 from j.skills skill where locate(:term,lower(skill))>0)";
        select = "select j";
        type = Job.class;
        order = f.oldest() ? "j.postedAt,j.id" : "j.postedAt desc,j.id desc";
      }
      case "companies" -> {
        from = " from Company c where 1=1";
        select = COMPANY;
        type = CompanyInfo.class;
        search =
            "locate(:term,lower(c.name))>0 or locate(:term,lower(c.industry))>0 or locate(:term,lower(c.location))>0";
        order = "c.name,c.id";
      }
      case "reviews", "feedback" -> {
        from = " from Review r join r.company c where 1=1";
        if (drawer) from += " and c.id=:company";
        else if (employer) from += " and c.id=:own";
        search =
            "locate(:term,lower(r.title))>0 or locate(:term,lower(c.name))>0 or locate(:term,lower(r.description))>0";
        select = "select r";
        type = Review.class;
        order = "r.createdAt desc,r.id desc";
      }
      case "applications" -> {
        allow(candidate || args.get("own") != null);
        from =
            " from Submission a where " + (candidate ? "a.candidateId=:uid" : "a.companyId=:own");
        if (present(f.stage())) {
          check(Arrays.stream(Submission.Stage.values()).anyMatch(s -> s.name().equals(f.stage())));
          from += " and a.status=:stage";
          args.put("stage", Submission.Stage.valueOf(f.stage()));
        }
        search =
            "locate(:term,lower(a.name))>0 or locate(:term,lower(a.title))>0 or locate(:term,lower(a.companyName))>0 or locate(:term,lower(a.email))>0";
        select = "select a";
        type = Submission.class;
        order = "a.createdAt desc,a.id desc";
      }
      case "users" -> {
        allow(admin(u));
        from = " from User u where 1=1";
        select = "select u";
        type = User.class;
        search =
            "locate(:term,lower(u.email))>0 or locate(:term,lower(u.name))>0 or locate(:term,lower(u.role))>0";
        order = "u.id desc";
      }
      case "notifications" -> {
        from = " from Notice n where n.recipient=:uid";
        select = "select n";
        type = Notice.class;
        search = "locate(:term,lower(n.message))>0";
        order = "n.createdAt desc,n.id desc";
      }
      default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
    if (present(f.search())) from += " and (" + search + ")";
    long total = count(from, args);
    int page = (int) Math.min(f.page(), Math.max(0, total - 1) / f.size());
    PageRequest request = PageRequest.of(page, f.size());
    // Fetch only to-one associations in the limited query. Skills load in a batch.
    if (type == Job.class || type == Review.class)
      from =
          from.replace("join j.company c", "join fetch j.company c")
              .replace("join r.company c", "join fetch r.company c");
    List<?> items =
        query(select + from + " order by " + order, type, args)
            .setFirstResult(Math.toIntExact(request.getOffset()))
            .setMaxResults(request.getPageSize())
            .getResultList();
    List<Long> saved = List.of(), applied = List.of();
    if (type == Job.class) {
      var jobs = items.stream().map(Job.class::cast).map(JobResponse::from).toList();
      items = jobs;
      if (candidate && !jobs.isEmpty()) {
        args.put("ids", jobs.stream().map(JobResponse::getId).toList());
        saved =
            query(
                    "select s.job.id from SavedJob s where s.user.id=:uid and s.job.id in :ids",
                    Long.class,
                    args)
                .getResultList();
        applied =
            query(
                    "select a.jobId from Submission a where a.candidateId=:uid and a.jobId in :ids",
                    Long.class,
                    args)
                .getResultList();
      }
    }
    if (type == Review.class)
      items = items.stream().map(Review.class::cast).map(ReviewResponse::from).toList();
    ReviewResponse mine = null;
    if (view.equals("feedback") && candidate)
      mine =
          query(
                  "from Review r join fetch r.company where r.company.id=:company and r.authorId=:uid",
                  Review.class,
                  args)
              .getResultStream()
              .findFirst()
              .map(ReviewResponse::from)
              .orElse(null);
    return new Result(
        items,
        total,
        page,
        unread,
        f.summary() && !drawer ? u : null,
        metrics,
        saved,
        applied,
        view.equals("openings") && f.summary() ? company(f.company()) : null,
        mine);
  }
}
