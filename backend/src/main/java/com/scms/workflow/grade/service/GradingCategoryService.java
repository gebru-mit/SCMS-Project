package com.scms.workflow.grade.service;

import com.scms.common.exception.ForbiddenException;
import com.scms.common.exception.ResourceNotFoundException;
import com.scms.core.course.domain.Course;
import com.scms.core.course.repository.CourseRepository;
import com.scms.core.enrollment.domain.EnrollmentStatus;
import com.scms.core.enrollment.repository.EnrollmentRepository;
import com.scms.foundation.user.repository.InstructorRepository;
import com.scms.foundation.user.repository.StudentRepository;
import com.scms.foundation.user.service.UserService;
import com.scms.workflow.grade.domain.GradingCategory;
import com.scms.workflow.grade.dto.GradingCategoryCreateRequest;
import com.scms.workflow.grade.dto.GradingCategoryResponse;
import com.scms.workflow.grade.repository.GradingCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GradingCategoryService {

    private final GradingCategoryRepository gradingCategoryRepository;
    private final CourseRepository courseRepository;
    private final InstructorRepository instructorRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;

    public GradingCategoryService(
            GradingCategoryRepository gradingCategoryRepository,
            CourseRepository courseRepository,
            InstructorRepository instructorRepository,
            EnrollmentRepository enrollmentRepository,
            StudentRepository studentRepository) {
        this.gradingCategoryRepository = gradingCategoryRepository;
        this.courseRepository = courseRepository;
        this.instructorRepository = instructorRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<GradingCategoryResponse> listByCourse(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        ensureCanAccessCourse(course);
        return gradingCategoryRepository.findByCourse_IdOrderByDisplayOrderAsc(courseId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public GradingCategoryResponse create(GradingCategoryCreateRequest request) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        if (instructorRepository.findById(userId).isEmpty()) {
            throw new ForbiddenException("Only instructors can create grading categories");
        }
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        ensureInstructorOwnsCourse(course);

        GradingCategory category = new GradingCategory();
        category.setCourse(course);
        category.setName(request.getName().trim());
        category.setWeightPercent(request.getWeightPercent());
        category.setDisplayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0);
        category = gradingCategoryRepository.save(category);
        return toResponse(category);
    }

    private void ensureInstructorOwnsCourse(Course course) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null || course.getInstructor() == null || !course.getInstructor().getInstructorId().equals(userId)) {
            throw new ForbiddenException("You can only manage grading categories for your own course");
        }
    }

    private void ensureCanAccessCourse(Course course) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        if (instructorRepository.findById(userId).isPresent()) {
            ensureInstructorOwnsCourse(course);
        } else {
            if (!enrollmentRepository.existsByStudent_StudentIdAndCourse_IdAndStatus(userId, course.getId(), EnrollmentStatus.ENROLLED)) {
                throw new ForbiddenException("You do not have access to this course");
            }
        }
    }

    private GradingCategoryResponse toResponse(GradingCategory g) {
        return GradingCategoryResponse.builder()
                .id(g.getId())
                .courseId(g.getCourse().getId())
                .name(g.getName())
                .weightPercent(g.getWeightPercent())
                .displayOrder(g.getDisplayOrder())
                .build();
    }
}
