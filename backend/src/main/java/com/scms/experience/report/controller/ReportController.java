package com.scms.experience.report.controller;

import com.scms.experience.report.dto.EnrollmentReportResponse;
import com.scms.experience.report.dto.InstructorReportResponse;
import com.scms.experience.report.dto.PerformanceReportResponse;
import com.scms.experience.report.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/enrollments")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INSTRUCTOR')")
    public ResponseEntity<EnrollmentReportResponse> getEnrollmentReport(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Long courseId) {
        return ResponseEntity.ok(reportService.getEnrollmentReport(department, courseId));
    }

    @GetMapping("/performance")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INSTRUCTOR')")
    public ResponseEntity<PerformanceReportResponse> getPerformanceReport(
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long assignmentId) {
        return ResponseEntity.ok(reportService.getPerformanceReport(courseId, assignmentId));
    }

    @GetMapping("/instructor")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InstructorReportResponse> getInstructorReport(
            @RequestParam Long instructorId) {
        return ResponseEntity.ok(reportService.getInstructorReport(instructorId));
    }
}
