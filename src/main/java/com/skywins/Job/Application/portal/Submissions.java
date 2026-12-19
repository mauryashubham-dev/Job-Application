package com.skywins.Job.Application.portal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
interface Submissions extends JpaRepository<Submission,Long>{
 List<Submission> findByCandidateIdOrderByIdDesc(Long candidateId);
 List<Submission> findByCompanyIdOrderByIdDesc(Long companyId);
}
