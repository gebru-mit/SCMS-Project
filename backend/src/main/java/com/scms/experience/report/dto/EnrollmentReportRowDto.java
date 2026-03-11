package com.scms.experience.report.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnrollmentReportRowDto {

    private String department;
    private Long courseId;
    private String courseCode;
    private String courseTitle;
    private long enrolledCount;
    private long completedCount;
    private long withdrawnCount;
}
