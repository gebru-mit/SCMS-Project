package com.scms.experience.report.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstructorCourseRowDto {

    private Long courseId;
    private String courseCode;
    private String title;
    private long enrollmentCount;
    private double averageRating;
    private long reviewCount;
}
