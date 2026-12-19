package com.skywins.Job.Application.notification;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor
public class Notice {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long recipient;

  @Column(length = 600)
  private String message;

  private Instant createdAt = Instant.now();
  private boolean seen;

  public Notice(Long recipient, String message) {
    this.recipient = recipient;
    this.message = message;
  }

  public void markRead() {
    seen = true;
  }
}
