package com.scms.workflow.grade.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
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
public class GradeUpdateRequest {

    @DecimalMin(value = "0", inclusive = true)
    @DecimalMax(value = "999.99", inclusive = true)
    private BigDecimal score;

    @Size(max = 2)
    private String letterGrade;

    @Size(max = 2000)
    private String feedback;
}
