package com.skywins.Job.Application.notification;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
  List<Notice> findByRecipientOrderByIdDesc(Long recipient);
}
