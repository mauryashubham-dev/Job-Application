package com.skywins.Job.Application.portal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
interface Notices extends JpaRepository<Notice,Long>{
 List<Notice> findByRecipientOrderByIdDesc(Long recipient);
}
