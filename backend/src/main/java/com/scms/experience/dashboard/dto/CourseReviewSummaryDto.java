package com.scms.experience.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseReviewSummaryDto {

    private Long courseId;
    private String courseCode;
    private String courseTitle;
    private double averageRating;
    private long reviewCount;
}
