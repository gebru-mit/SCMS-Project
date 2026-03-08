package com.scms.workflow.grade.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GradeResponse {

    private Long id;
    private Long enrollmentId;
    private Long assignmentId;
    private Long studentId;
    private Long courseId;
    private String assignmentTitle;
    private BigDecimal score;
    private String letterGrade;
    private String feedback;
    private LocalDateTime gradedAt;
}
