package com.scms.workflow.grade.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GradingCategoryCreateRequest {

    /** Set from path /api/courses/{courseId}/grading-categories; not required in body. */
    private Long courseId;

    @NotNull
    @Size(min = 1, max = 100)
    private String name;

    @NotNull
    @DecimalMin(value = "0", inclusive = true)
    @DecimalMax(value = "100", inclusive = true)
    private BigDecimal weightPercent;

    private Integer displayOrder;
}
