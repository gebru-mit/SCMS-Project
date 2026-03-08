package com.scms.workflow.grade.controller;

import com.scms.workflow.grade.dto.GradeCreateRequest;
import com.scms.workflow.grade.dto.GradePageResponse;
import com.scms.workflow.grade.dto.GradeResponse;
import com.scms.workflow.grade.dto.GradeUpdateRequest;
import com.scms.workflow.grade.dto.GradeWeightedSummaryResponse;
import com.scms.workflow.grade.service.GradeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grades")
public class GradeController {

    private final GradeService gradeService;

    public GradeController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    @PostMapping
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<GradeResponse> create(@Valid @RequestBody GradeCreateRequest request) {
        GradeResponse response = gradeService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<GradeResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody GradeUpdateRequest request) {
        GradeResponse response = gradeService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<GradePageResponse> list(
            @RequestParam(required = false) Long enrollmentId,
            @RequestParam(required = false) Long assignmentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "gradedAt") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        if (enrollmentId != null) {
            GradePageResponse response = gradeService.listByEnrollment(enrollmentId, pageable);
            return ResponseEntity.ok(response);
        }
        if (assignmentId != null) {
            GradePageResponse response = gradeService.listByAssignment(assignmentId, pageable);
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.badRequest().build();
    }

    @GetMapping("/weighted")
    public ResponseEntity<GradeWeightedSummaryResponse> getWeightedSummary(
            @RequestParam Long courseId,
            @RequestParam Long enrollmentId) {
        GradeWeightedSummaryResponse response = gradeService.getWeightedSummary(courseId, enrollmentId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GradeResponse> getById(@PathVariable Long id) {
        GradeResponse response = gradeService.getById(id);
        return ResponseEntity.ok(response);
    }
}
