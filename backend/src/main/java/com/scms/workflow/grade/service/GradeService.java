package com.scms.workflow.grade.service;

import com.scms.common.exception.DuplicateGradeException;
import com.scms.common.exception.ForbiddenException;
import com.scms.common.exception.ResourceNotFoundException;
import com.scms.core.course.domain.Course;
import com.scms.core.course.repository.CourseRepository;
import com.scms.core.enrollment.domain.Enrollment;
import com.scms.core.enrollment.domain.EnrollmentStatus;
import com.scms.core.enrollment.repository.EnrollmentRepository;
import com.scms.foundation.user.repository.InstructorRepository;
import com.scms.foundation.user.repository.StudentRepository;
import com.scms.foundation.user.service.UserService;
import com.scms.workflow.assignment.domain.Assignment;
import com.scms.workflow.assignment.repository.AssignmentRepository;
import com.scms.workflow.grade.domain.Grade;
import com.scms.workflow.grade.domain.GradingCategory;
import com.scms.workflow.grade.dto.GradeCreateRequest;
import com.scms.workflow.grade.dto.GradePageResponse;
import com.scms.workflow.grade.dto.GradeResponse;
import com.scms.workflow.grade.dto.GradeUpdateRequest;
import com.scms.workflow.grade.dto.GradeWeightedSummaryResponse;
import com.scms.workflow.grade.dto.GradingCategoryResponse;
import com.scms.workflow.grade.repository.GradeRepository;
import com.scms.workflow.grade.repository.GradingCategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class GradeService {

    private final GradeRepository gradeRepository;
    private final GradingCategoryRepository gradingCategoryRepository;
    private final AssignmentRepository assignmentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final InstructorRepository instructorRepository;
    private final StudentRepository studentRepository;

    public GradeService(
            GradeRepository gradeRepository,
            GradingCategoryRepository gradingCategoryRepository,
            AssignmentRepository assignmentRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository,
            InstructorRepository instructorRepository,
            StudentRepository studentRepository) {
        this.gradeRepository = gradeRepository;
        this.gradingCategoryRepository = gradingCategoryRepository;
        this.assignmentRepository = assignmentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.instructorRepository = instructorRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional
    public GradeResponse create(GradeCreateRequest request) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        if (instructorRepository.findById(userId).isEmpty()) {
            throw new ForbiddenException("Only instructors can assign grades");
        }
        Enrollment enrollment = enrollmentRepository.findById(request.getEnrollmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));
        Assignment assignment = assignmentRepository.findById(request.getAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
        if (!assignment.getCourse().getId().equals(enrollment.getCourse().getId())) {
            throw new ForbiddenException("Assignment does not belong to the enrollment's course");
        }
        ensureInstructorOwnsCourse(assignment.getCourse(), userId);
        if (gradeRepository.findByEnrollment_IdAndAssignment_Id(request.getEnrollmentId(), request.getAssignmentId()).isPresent()) {
            throw new DuplicateGradeException("A grade already exists for this enrollment and assignment. Use update to change it.");
        }

        Grade grade = new Grade();
        grade.setEnrollment(enrollment);
        grade.setAssignment(assignment);
        grade.setScore(request.getScore());
        grade.setLetterGrade(request.getLetterGrade() != null ? request.getLetterGrade().trim() : null);
        grade.setFeedback(request.getFeedback() != null ? request.getFeedback().trim() : null);
        grade.setGradedAt(LocalDateTime.now());
        grade = gradeRepository.save(grade);

        // Mark enrollment as completed once a grade is recorded
        enrollment.setStatus(EnrollmentStatus.COMPLETED);
        enrollmentRepository.save(enrollment);

        return toGradeResponse(grade);
    }

    @Transactional
    public GradeResponse update(Long gradeId, GradeUpdateRequest request) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        Grade grade = gradeRepository.findById(gradeId)
                .orElseThrow(() -> new ResourceNotFoundException("Grade not found"));
        ensureInstructorOwnsCourse(grade.getAssignment().getCourse(), userId);
        // Final approval: when schema supports an approved flag, throw GradeLockedException here if grade is approved.
        // if (grade.isApproved()) throw new GradeLockedException("Grade is locked and cannot be edited");

        if (request.getScore() != null) {
            grade.setScore(request.getScore());
        }
        if (request.getLetterGrade() != null) {
            grade.setLetterGrade(request.getLetterGrade().trim().isEmpty() ? null : request.getLetterGrade().trim());
        }
        if (request.getFeedback() != null) {
            grade.setFeedback(request.getFeedback().trim().isEmpty() ? null : request.getFeedback().trim());
        }
        grade.setGradedAt(LocalDateTime.now());
        grade = gradeRepository.save(grade);
        return toGradeResponse(grade);
    }

    @Transactional(readOnly = true)
    public GradeResponse getById(Long gradeId) {
        Grade grade = gradeRepository.findById(gradeId)
                .orElseThrow(() -> new ResourceNotFoundException("Grade not found"));
        ensureCanAccessGrade(grade);
        return toGradeResponse(grade);
    }

    @Transactional(readOnly = true)
    public GradePageResponse listByEnrollment(Long enrollmentId, Pageable pageable) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));
        ensureCanAccessEnrollment(enrollment);
        Page<Grade> page = gradeRepository.findAllByEnrollment_Id(enrollmentId, pageable);
        return toPageResponse(page);
    }

    @Transactional(readOnly = true)
    public GradePageResponse listByAssignment(Long assignmentId, Pageable pageable) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
        Long userId = UserService.getCurrentUserId();
        if (userId == null || instructorRepository.findById(userId).isEmpty()) {
            throw new ForbiddenException("Only instructors can list grades by assignment");
        }
        ensureInstructorOwnsCourse(assignment.getCourse(), userId);
        Page<Grade> page = gradeRepository.findAllByAssignment_Id(assignmentId, pageable);
        return toPageResponse(page);
    }

    @Transactional(readOnly = true)
    public GradeWeightedSummaryResponse getWeightedSummary(Long courseId, Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));
        if (!enrollment.getCourse().getId().equals(courseId)) {
            throw new ForbiddenException("Enrollment does not belong to this course");
        }
        ensureCanAccessEnrollment(enrollment);

        List<GradingCategory> categories = gradingCategoryRepository.findByCourse_IdOrderByDisplayOrderAsc(courseId);
        List<GradingCategoryResponse> categoryDtos = categories.stream()
                .map(this::toCategoryResponse)
                .toList();

        List<Grade> grades = gradeRepository.findAllByEnrollment_Id(enrollmentId, Pageable.unpaged()).getContent();
        BigDecimal weightedAverage;
        if (grades.isEmpty()) {
            weightedAverage = null;
        } else {
            // Schema has no assignment->category mapping; use simple average of scores
            BigDecimal sum = grades.stream().map(Grade::getScore).reduce(BigDecimal.ZERO, BigDecimal::add);
            weightedAverage = sum.divide(BigDecimal.valueOf(grades.size()), 2, RoundingMode.HALF_UP);
        }

        return GradeWeightedSummaryResponse.builder()
                .enrollmentId(enrollmentId)
                .courseId(courseId)
                .studentId(enrollment.getStudent().getStudentId())
                .weightedAverage(weightedAverage)
                .categories(categoryDtos)
                .gradedCount(grades.size())
                .build();
    }

    private void ensureInstructorOwnsCourse(Course course, Long userId) {
        if (course.getInstructor() == null || !course.getInstructor().getInstructorId().equals(userId)) {
            throw new ForbiddenException("You can only manage grades for your own course");
        }
    }

    private void ensureCanAccessGrade(Grade grade) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        if (instructorRepository.findById(userId).isPresent()) {
            ensureInstructorOwnsCourse(grade.getAssignment().getCourse(), userId);
        } else {
            if (!grade.getEnrollment().getStudent().getStudentId().equals(userId)) {
                throw new ForbiddenException("You do not have access to this grade");
            }
        }
    }

    private void ensureCanAccessEnrollment(Enrollment enrollment) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        if (instructorRepository.findById(userId).isPresent()) {
            ensureInstructorOwnsCourse(enrollment.getCourse(), userId);
        } else {
            if (!enrollment.getStudent().getStudentId().equals(userId)) {
                throw new ForbiddenException("You do not have access to this enrollment");
            }
        }
    }

    private GradeResponse toGradeResponse(Grade g) {
        return GradeResponse.builder()
                .id(g.getId())
                .enrollmentId(g.getEnrollment().getId())
                .assignmentId(g.getAssignment().getId())
                .studentId(g.getEnrollment().getStudent().getStudentId())
                .courseId(g.getAssignment().getCourse().getId())
                .assignmentTitle(g.getAssignment().getTitle())
                .score(g.getScore())
                .letterGrade(g.getLetterGrade())
                .feedback(g.getFeedback())
                .gradedAt(g.getGradedAt())
                .build();
    }

    private GradingCategoryResponse toCategoryResponse(GradingCategory c) {
        return GradingCategoryResponse.builder()
                .id(c.getId())
                .courseId(c.getCourse().getId())
                .name(c.getName())
                .weightPercent(c.getWeightPercent())
                .displayOrder(c.getDisplayOrder())
                .build();
    }

    private GradePageResponse toPageResponse(Page<Grade> page) {
        return new GradePageResponse(
                page.getContent().stream().map(this::toGradeResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
