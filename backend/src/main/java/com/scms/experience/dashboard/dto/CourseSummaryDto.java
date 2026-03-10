package com.scms.experience.dashboard.dto;

import com.scms.core.course.domain.CourseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseSummaryDto {

    private Long courseId;
    private String courseCode;
    private String title;
    private CourseStatus status;
}
