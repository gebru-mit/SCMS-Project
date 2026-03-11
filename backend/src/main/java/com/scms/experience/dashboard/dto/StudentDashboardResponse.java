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
public class StudentDashboardResponse {

    private List<EnrollmentSummaryDto> currentEnrollments;
    private List<UpcomingDeadlineDto> upcomingDeadlines;
    private List<RecentGradeDto> recentGrades;
    private AcademicProgressDto academicProgress;
}
