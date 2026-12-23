package com.skywins.Job.Application.workspace;

import static org.junit.jupiter.api.Assertions.*;

import com.skywins.Job.Application.company.Company;
import com.skywins.Job.Application.job.Job;
import com.skywins.Job.Application.job.dto.JobResponse;
import com.skywins.Job.Application.user.User;
import com.skywins.Job.Application.workspace.WorkspaceService.Filters;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
@Transactional
class WorkspaceServiceTests {
  @Autowired WorkspaceService service;
  @Autowired EntityManager em;

  private Filters filter(int page, int size, String term, Long company) {
    return new Filters(page, size, term, false, null, null, null, null, null, company, null, true);
  }

  private User account(String role) {
    var u = new User();
    u.setRole(role);
    u.setEmail(UUID.randomUUID() + "@example.invalid");
    em.persist(u);
    return u;
  }

  @Test
  void searchBeforePagingAndClampAfterRemoval() {
    var seeker = account("USER");
    var employer = account("COMPANY");
    var company = new Company();
    company.setName(UUID.randomUUID().toString());
    company.setOwnerId(employer.getId());
    em.persist(company);
    employer.setCompanyId(company.getId());
    var posted = LocalDateTime.now();
    for (int n = 0; n < 12; n++) {
      var last =
          Job.builder()
              .title("Engineer " + n)
              .company(company)
              .postedAt(posted)
              .closed(n == 11)
              .skills(List.of("Angular"))
              .build();
      em.persist(last);
    }
    em.flush();
    em.clear();
    var first = service.page(seeker, "jobs", filter(0, 10, "angular", company.getId()));
    assertEquals(11, first.total());
    assertEquals(10, first.items().size());
    var second = service.page(seeker, "jobs", filter(1, 10, "angular", company.getId()));
    assertEquals(1, second.items().size());
    assertEquals("Engineer 0", ((JobResponse) second.items().get(0)).getTitle());
    var dashboard = service.page(employer, "dashboard", filter(0, 10, "Engineer 11", null));
    assertEquals(1, dashboard.total());
    assertEquals(11, dashboard.summary().active());
    assertEquals(11, dashboard.summary().own().openJobCount());
    em.find(Job.class, ((JobResponse) second.items().get(0)).getId()).setRemoved(true);
    em.flush();
    var clamped = service.page(seeker, "jobs", filter(1, 10, "angular", company.getId()));
    assertEquals(0, clamped.page());
    assertEquals(10, clamped.total());
  }

  @Test
  void restrictListsAndRejectInvalidPageSizes() {
    var u = account("USER");
    for (String view : List.of("users", "dashboard")) {
      var failure =
          assertThrows(
              ResponseStatusException.class,
              () -> service.page(u, view, filter(0, 10, null, null)));
      assertEquals(403, failure.getStatusCode().value());
    }
    var bad =
        assertThrows(
            ResponseStatusException.class,
            () -> service.page(u, "jobs", filter(0, 1000, null, null)));
    assertEquals(400, bad.getStatusCode().value());
  }
}
