package com.scms.experience.dashboard.controller;

import com.scms.experience.dashboard.dto.AdminDashboardResponse;
import com.scms.experience.dashboard.dto.InstructorDashboardResponse;
import com.scms.experience.dashboard.dto.StudentDashboardResponse;
import com.scms.experience.dashboard.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboards")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/student")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentDashboardResponse> getStudentDashboard() {
        return ResponseEntity.ok(dashboardService.getStudentDashboard());
    }

    @GetMapping("/instructor")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<InstructorDashboardResponse> getInstructorDashboard() {
        return ResponseEntity.ok(dashboardService.getInstructorDashboard());
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminDashboardResponse> getAdminDashboard() {
        return ResponseEntity.ok(dashboardService.getAdminDashboard());
    }
}
