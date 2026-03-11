package com.scms.experience.report.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerformanceReportRowDto {

    private Long assignmentId;
    private Long courseId;
    private String courseCode;
    private String assignmentTitle;
    private long submissionCount;
    private BigDecimal averageScore;
    private BigDecimal maxPoints;
}
