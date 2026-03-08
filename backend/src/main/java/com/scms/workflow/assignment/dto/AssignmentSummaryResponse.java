package com.scms.workflow.assignment.dto;

import com.scms.workflow.assignment.domain.SubmissionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignmentSummaryResponse {

    private Long id;
    private Long courseId;
    private String title;
    private LocalDate dueDate;
    private BigDecimal maxPoints;
    private SubmissionType submissionType;
}
