package com.scms.core.course.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseUpdateRequest {

    @Size(max = 255)
    private String title;

    private String description;

    @Positive
    private Integer credits;

    @Size(max = 100)
    private String department;

    @Size(max = 50)
    private String level;

    @Positive
    private Integer maxCapacity;
}
