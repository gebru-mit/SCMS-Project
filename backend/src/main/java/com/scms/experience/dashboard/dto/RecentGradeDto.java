package com.scms.experience.dashboard.dto;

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
public class RecentGradeDto {

    private Long gradeId;
    private Long assignmentId;
    private String assignmentTitle;
    private String courseCode;
    private BigDecimal pointsEarned;
    private BigDecimal maxPoints;
    private LocalDateTime gradedAt;
}
