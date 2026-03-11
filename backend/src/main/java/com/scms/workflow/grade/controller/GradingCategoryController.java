package com.scms.workflow.grade.controller;

import com.scms.workflow.grade.dto.GradingCategoryCreateRequest;
import com.scms.workflow.grade.dto.GradingCategoryResponse;
import com.scms.workflow.grade.service.GradingCategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/courses/{courseId}/grading-categories")
public class GradingCategoryController {

    private final GradingCategoryService gradingCategoryService;

    public GradingCategoryController(GradingCategoryService gradingCategoryService) {
        this.gradingCategoryService = gradingCategoryService;
    }

    @GetMapping
    public ResponseEntity<List<GradingCategoryResponse>> listByCourse(@PathVariable Long courseId) {
        List<GradingCategoryResponse> response = gradingCategoryService.listByCourse(courseId);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<GradingCategoryResponse> create(
            @PathVariable Long courseId,
            @Valid @RequestBody GradingCategoryCreateRequest request) {
        GradingCategoryCreateRequest bound = GradingCategoryCreateRequest.builder()
                .courseId(courseId)
                .name(request.getName())
                .weightPercent(request.getWeightPercent())
                .displayOrder(request.getDisplayOrder())
                .build();
        GradingCategoryResponse response = gradingCategoryService.create(bound);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
