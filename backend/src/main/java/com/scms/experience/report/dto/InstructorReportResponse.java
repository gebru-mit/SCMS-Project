package com.scms.experience.report.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstructorReportResponse {

    private Long instructorId;
    private String instructorName;
    private List<InstructorCourseRowDto> courses;
}
