package com.skywins.Job.Application.portal;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity @Getter @Setter
@Table(uniqueConstraints=@UniqueConstraint(columnNames={"candidate_id","job_id"}))
public class Submission {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Version private Long version;
 @Column(name="candidate_id") private Long candidateId;
 @Column(name="job_id") private Long jobId;
 private Long companyId;
 private String title,companyName,name,email,skills,experience;
 @JsonIgnore private String resumeKey;
 @Column(length=2000) private String letter;
 private Instant createdAt=Instant.now();
 enum Stage { APPLIED, UNDER_REVIEW, SHORTLISTED, INTERVIEW, SELECTED, REJECTED }
 @Enumerated(EnumType.STRING) private Stage status=Stage.APPLIED;
 boolean canMove(Stage next){
 return status!=Stage.SELECTED && status!=Stage.REJECTED && (next==Stage.REJECTED || next!=null && next.ordinal()==status.ordinal()+1);
 }
}
