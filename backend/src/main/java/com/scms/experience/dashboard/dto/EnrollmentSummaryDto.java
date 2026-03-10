package com.scms.experience.dashboard.dto;

import com.scms.core.enrollment.domain.EnrollmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnrollmentSummaryDto {

    private Long enrollmentId;
    private Long courseId;
    private String courseCode;
    private String courseTitle;
    private EnrollmentStatus status;
    private LocalDate enrollmentDate;
}
