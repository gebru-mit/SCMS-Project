package com.scms.core.course.dto;

import com.scms.core.course.domain.CourseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseResponse {

    private Long id;
    private String courseCode;
    private String title;
    private String description;
    private Integer credits;
    private String department;
    private String level;
    private Integer maxCapacity;
    private Integer currentEnrollment;
    private CourseStatus status;
    private Long instructorId;
    private String instructorName;
    private LocalDateTime createdAt;
}
