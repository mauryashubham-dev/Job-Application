package com.skywins.Job.Application.portal;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
@Entity @Getter @NoArgsConstructor
public class Notice {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private Long recipient;
 @Column(length=600) private String message;
 private Instant createdAt=Instant.now();
 private boolean seen;
 Notice(Long recipient,String message){this.recipient=recipient;this.message=message;}
 void markRead(){seen=true;}
}
