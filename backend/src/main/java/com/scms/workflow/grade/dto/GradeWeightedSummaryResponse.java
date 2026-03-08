package com.scms.workflow.grade.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GradeWeightedSummaryResponse {

    private Long enrollmentId;
    private Long courseId;
    private Long studentId;
    /** Weighted average based on grading categories; or simple average if no categories. */
    private BigDecimal weightedAverage;
    /** Category breakdown: name, weight, contribution (optional). */
    private List<GradingCategoryResponse> categories;
    /** Count of graded assignments. */
    private int gradedCount;
}
