package com.scms.experience.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstructorDashboardResponse {

    private List<CourseSummaryDto> courses;
    private List<AssignmentPendingDto> assignmentsWithPendingSubmissions;
    private List<CourseReviewSummaryDto> courseReviewSummaries;
}
