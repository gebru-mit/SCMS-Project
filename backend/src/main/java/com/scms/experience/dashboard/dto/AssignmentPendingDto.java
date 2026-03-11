package com.scms.experience.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignmentPendingDto {

    private Long assignmentId;
    private Long courseId;
    private String courseCode;
    private String title;
    private LocalDate dueDate;
    private long pendingSubmissionCount;
}
