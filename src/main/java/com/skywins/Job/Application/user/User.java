package com.skywins.Job.Application.user;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String name;

  @Column(unique = true, nullable = false)
  private String email;

  @com.fasterxml.jackson.annotation.JsonIgnore private String password;
  private Boolean disabled;
  private String skills;
  private String experience;
  @com.fasterxml.jackson.annotation.JsonIgnore private String resumeKey;

  public boolean isResumeAvailable() {
    return resumeKey != null;
  }

  private String role;

  private Long companyId;
}
