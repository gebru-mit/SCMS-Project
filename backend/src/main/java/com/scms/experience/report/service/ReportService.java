package com.scms.experience.report.service;

import com.scms.common.exception.ForbiddenException;
import com.scms.common.exception.ResourceNotFoundException;
import com.scms.core.course.domain.Course;
import com.scms.core.course.repository.CourseRepository;
import com.scms.core.enrollment.domain.Enrollment;
import com.scms.core.enrollment.domain.EnrollmentStatus;
import com.scms.core.enrollment.repository.EnrollmentRepository;
import com.scms.experience.report.dto.EnrollmentReportResponse;
import com.scms.experience.report.dto.EnrollmentReportRowDto;
import com.scms.experience.report.dto.InstructorCourseRowDto;
import com.scms.experience.report.dto.InstructorReportResponse;
import com.scms.experience.report.dto.PerformanceReportResponse;
import com.scms.experience.report.dto.PerformanceReportRowDto;
import com.scms.experience.review.domain.Review;
import com.scms.experience.review.repository.ReviewRepository;
import com.scms.foundation.user.domain.Instructor;
import com.scms.foundation.user.domain.User;
import com.scms.foundation.user.repository.InstructorRepository;
import com.scms.foundation.user.repository.UserRepository;
import com.scms.foundation.user.service.UserService;
import com.scms.workflow.assignment.domain.Assignment;
import com.scms.workflow.assignment.repository.AssignmentRepository;
import com.scms.workflow.assignment.repository.AssignmentSubmissionRepository;
import com.scms.workflow.grade.domain.Grade;
import com.scms.workflow.grade.repository.GradeRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final AssignmentRepository assignmentRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final GradeRepository gradeRepository;
    private final ReviewRepository reviewRepository;
    private final InstructorRepository instructorRepository;
    private final UserRepository userRepository;

    public ReportService(
            EnrollmentRepository enrollmentRepository,
            CourseRepository courseRepository,
            AssignmentRepository assignmentRepository,
            AssignmentSubmissionRepository submissionRepository,
            GradeRepository gradeRepository,
            ReviewRepository reviewRepository,
            InstructorRepository instructorRepository,
            UserRepository userRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.gradeRepository = gradeRepository;
        this.reviewRepository = reviewRepository;
        this.instructorRepository = instructorRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public EnrollmentReportResponse getEnrollmentReport(String department, Long courseId) {
        ensureAdminOrInstructor();

        List<Course> courses;
        if (courseId != null) {
            courses = courseRepository.findById(courseId)
                    .map(List::of)
                    .orElse(List.of());
        } else if (department != null && !department.isBlank()) {
            courses = courseRepository.findAllByDepartment(department, PageRequest.of(0, 500)).getContent();
        } else {
            courses = courseRepository.findAll(PageRequest.of(0, 500)).getContent();
        }

        List<EnrollmentReportRowDto> rows = new ArrayList<>();
        for (Course c : courses) {
            List<Enrollment> enrollments = enrollmentRepository
                    .findAllByCourse_Id(c.getId(), PageRequest.of(0, 10000))
                    .getContent();
            long enrolled = enrollments.stream().filter(e -> e.getStatus() == EnrollmentStatus.ENROLLED).count();
            long completed = enrollments.stream().filter(e -> e.getStatus() == EnrollmentStatus.COMPLETED).count();
            long withdrawn = enrollments.stream().filter(e -> e.getStatus() == EnrollmentStatus.WITHDRAWN).count();
            rows.add(EnrollmentReportRowDto.builder()
                    .department(c.getDepartment())
                    .courseId(c.getId())
                    .courseCode(c.getCourseCode())
                    .courseTitle(c.getTitle())
                    .enrolledCount(enrolled)
                    .completedCount(completed)
                    .withdrawnCount(withdrawn)
                    .build());
        }
        return EnrollmentReportResponse.builder().rows(rows).build();
    }

    @Transactional(readOnly = true)
    public PerformanceReportResponse getPerformanceReport(Long courseId, Long assignmentId) {
        ensureAdminOrInstructor();

        List<PerformanceReportRowDto> rows = new ArrayList<>();
        if (assignmentId != null) {
            Assignment assignment = assignmentRepository.findById(assignmentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
            List<Grade> grades = gradeRepository.findAllByAssignment_Id(assignmentId, PageRequest.of(0, 5000)).getContent();
            long count = grades.size();
            BigDecimal avg = grades.isEmpty()
                    ? BigDecimal.ZERO
                    : grades.stream().map(Grade::getScore).reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
            rows.add(PerformanceReportRowDto.builder()
                    .assignmentId(assignment.getId())
                    .courseId(assignment.getCourse().getId())
                    .courseCode(assignment.getCourse().getCourseCode())
                    .assignmentTitle(assignment.getTitle())
                    .submissionCount(count)
                    .averageScore(avg)
                    .maxPoints(assignment.getMaxPoints())
                    .build());
        } else if (courseId != null) {
            List<Assignment> assignments = assignmentRepository
                    .findAllByCourse_Id(courseId, PageRequest.of(0, 200)).getContent();
            for (Assignment a : assignments) {
                List<Grade> grades = gradeRepository.findAllByAssignment_Id(a.getId(), PageRequest.of(0, 5000)).getContent();
                long count = grades.size();
                BigDecimal avg = grades.isEmpty()
                        ? BigDecimal.ZERO
                        : grades.stream().map(Grade::getScore).reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
                rows.add(PerformanceReportRowDto.builder()
                        .assignmentId(a.getId())
                        .courseId(a.getCourse().getId())
                        .courseCode(a.getCourse().getCourseCode())
                        .assignmentTitle(a.getTitle())
                        .submissionCount(count)
                        .averageScore(avg)
                        .maxPoints(a.getMaxPoints())
                        .build());
            }
        }
        return PerformanceReportResponse.builder().rows(rows).build();
    }

    @Transactional(readOnly = true)
    public InstructorReportResponse getInstructorReport(Long instructorId) {
        ensureAdmin();

        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found"));
        User user = userRepository.findById(instructor.getInstructorId())
                .orElse(null);
        String name = user != null ? user.getFirstName() + " " + user.getLastName() : "Unknown";

        List<Course> courses = courseRepository
                .findAllByInstructor_InstructorId(instructorId, PageRequest.of(0, 100))
                .getContent();

        List<InstructorCourseRowDto> courseRows = new ArrayList<>();
        for (Course c : courses) {
            long enrollmentCount = enrollmentRepository.findAllByCourse_Id(c.getId(), PageRequest.of(0, 10000)).getTotalElements();
            List<Review> reviews = reviewRepository.findAllByCourse_Id(c.getId(), PageRequest.of(0, 1000)).getContent();
            double avgRating = reviews.isEmpty()
                    ? 0.0
                    : reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
            courseRows.add(InstructorCourseRowDto.builder()
                    .courseId(c.getId())
                    .courseCode(c.getCourseCode())
                    .title(c.getTitle())
                    .enrollmentCount(enrollmentCount)
                    .averageRating(Math.round(avgRating * 100.0) / 100.0)
                    .reviewCount(reviews.size())
                    .build());
        }

        return InstructorReportResponse.builder()
                .instructorId(instructor.getInstructorId())
                .instructorName(name)
                .courses(courseRows)
                .build();
    }

    private void ensureAdmin() {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) throw new ForbiddenException("Authentication required");
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null
                || auth.getAuthorities().stream().noneMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()))) {
            throw new ForbiddenException("Only admins can access this report");
        }
    }

    private void ensureAdminOrInstructor() {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) throw new ForbiddenException("Authentication required");
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) throw new ForbiddenException("Access denied");
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        boolean instructor = auth.getAuthorities().stream().anyMatch(a -> "ROLE_INSTRUCTOR".equals(a.getAuthority()));
        if (!admin && !instructor) {
            throw new ForbiddenException("Only admins or instructors can access reports");
        }
    }
}
