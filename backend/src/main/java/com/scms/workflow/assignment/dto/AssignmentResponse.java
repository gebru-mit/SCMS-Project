package com.scms.workflow.assignment.dto;

import com.scms.workflow.assignment.domain.SubmissionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignmentResponse {

    private Long id;
    private Long courseId;
    private String courseCode;
    private String courseTitle;
    private String title;
    private String description;
    private LocalDate dueDate;
    private BigDecimal maxPoints;
    private SubmissionType submissionType;
    private LocalDateTime createdAt;
}
