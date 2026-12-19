package com.skywins.Job.Application.application;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
  List<Submission> findByCandidateIdOrderByIdDesc(Long candidateId);

  List<Submission> findByCompanyIdOrderByIdDesc(Long companyId);
}
