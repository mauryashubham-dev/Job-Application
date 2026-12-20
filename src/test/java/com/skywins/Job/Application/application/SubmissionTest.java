package com.skywins.Job.Application.application;

import static com.skywins.Job.Application.application.Submission.Stage.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SubmissionTest {
  @Test
  void stageOrderAndTerminalDecisions() {
    Submission s = new Submission();
    assertFalse(s.canMove(SELECTED));
    for (var stage : new Submission.Stage[] {UNDER_REVIEW, SHORTLISTED, INTERVIEW, SELECTED}) {
      assertTrue(s.canMove(REJECTED));
      assertTrue(s.canMove(stage));
      s.setStatus(stage);
    }
    assertFalse(s.canMove(REJECTED));
    s.setStatus(REJECTED);
    assertFalse(s.canMove(UNDER_REVIEW));
  }
}
