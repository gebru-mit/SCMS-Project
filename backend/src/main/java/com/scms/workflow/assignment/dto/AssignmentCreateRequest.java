package com.scms.workflow.assignment.dto;

import com.scms.workflow.assignment.domain.SubmissionType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class AssignmentCreateRequest {

    @NotNull(message = "Course ID is required")
    private Long courseId;

    @NotNull
    @Size(min = 1, max = 255)
    private String title;

    @Size(max = 5000)
    private String description;

    @NotNull
    private LocalDate dueDate;

    @NotNull
    @DecimalMin(value = "0", inclusive = true)
    @DecimalMax(value = "999.99", inclusive = true)
    private BigDecimal maxPoints;

    @NotNull
    private SubmissionType submissionType;
}
