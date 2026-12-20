package com.skywins.Job.Application.application.dto;

import com.skywins.Job.Application.application.Submission;

public record Decision(Submission.Stage status) {}
