package com.scms.core.course.dto;

import com.scms.core.course.domain.CourseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseSummaryResponse {

    private Long id;
    private String courseCode;
    private String title;
    private Integer credits;
    private String department;
    private CourseStatus status;
    private Integer maxCapacity;
    private Integer currentEnrollment;
    private Long instructorId;
    private String instructorName;
}
