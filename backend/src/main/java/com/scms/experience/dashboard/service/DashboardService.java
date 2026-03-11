package com.scms.experience.dashboard.service;

import com.scms.common.exception.ForbiddenException;
import com.scms.core.course.domain.Course;
import com.scms.core.course.domain.CourseStatus;
import com.scms.core.course.repository.CourseRepository;
import com.scms.core.enrollment.domain.Enrollment;
import com.scms.core.enrollment.domain.EnrollmentStatus;
import com.scms.core.enrollment.repository.EnrollmentRepository;
import com.scms.experience.dashboard.dto.AcademicProgressDto;
import com.scms.experience.dashboard.dto.AdminDashboardResponse;
import com.scms.experience.dashboard.dto.AssignmentPendingDto;
import com.scms.experience.dashboard.dto.CourseReviewSummaryDto;
import com.scms.experience.dashboard.dto.CourseSummaryDto;
import com.scms.experience.dashboard.dto.EnrollmentSummaryDto;
import com.scms.experience.dashboard.dto.InstructorDashboardResponse;
import com.scms.experience.dashboard.dto.RecentGradeDto;
import com.scms.experience.dashboard.dto.StudentDashboardResponse;
import com.scms.experience.dashboard.dto.UpcomingDeadlineDto;
import com.scms.experience.review.domain.Review;
import com.scms.experience.review.repository.ReviewRepository;
import com.scms.foundation.user.domain.Student;
import com.scms.foundation.user.repository.InstructorRepository;
import com.scms.foundation.user.repository.StudentRepository;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private static final int UPCOMING_DEADLINES_LIMIT = 10;
    private static final int RECENT_GRADES_LIMIT = 10;
    private static final int ENROLLMENTS_FOR_GRADES = 20;

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final AssignmentRepository assignmentRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final GradeRepository gradeRepository;
    private final ReviewRepository reviewRepository;
    private final StudentRepository studentRepository;
    private final InstructorRepository instructorRepository;
    private final UserRepository userRepository;

    public DashboardService(
            EnrollmentRepository enrollmentRepository,
            CourseRepository courseRepository,
            AssignmentRepository assignmentRepository,
            AssignmentSubmissionRepository submissionRepository,
            GradeRepository gradeRepository,
            ReviewRepository reviewRepository,
            StudentRepository studentRepository,
            InstructorRepository instructorRepository,
            UserRepository userRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.gradeRepository = gradeRepository;
        this.reviewRepository = reviewRepository;
        this.studentRepository = studentRepository;
        this.instructorRepository = instructorRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public StudentDashboardResponse getStudentDashboard() {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        Student student = studentRepository.findById(userId)
                .orElseThrow(() -> new ForbiddenException("Only students can access the student dashboard"));

        List<Enrollment> enrollments = enrollmentRepository
                .findAllByStudent_StudentId(student.getStudentId(), PageRequest.of(0, 100))
                .getContent();
        List<Enrollment> activeEnrollments = enrollments.stream()
                .filter(e -> e.getStatus() == EnrollmentStatus.ENROLLED || e.getStatus() == EnrollmentStatus.COMPLETED)
                .collect(Collectors.toList());

        List<EnrollmentSummaryDto> enrollmentSummaries = activeEnrollments.stream()
                .map(e -> EnrollmentSummaryDto.builder()
                        .enrollmentId(e.getId())
                        .courseId(e.getCourse().getId())
                        .courseCode(e.getCourse().getCourseCode())
                        .courseTitle(e.getCourse().getTitle())
                        .status(e.getStatus())
                        .enrollmentDate(e.getEnrollmentDate())
                        .build())
                .collect(Collectors.toList());

        List<UpcomingDeadlineDto> deadlines = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (Enrollment e : activeEnrollments) {
            if (e.getStatus() != EnrollmentStatus.ENROLLED) continue;
            Long courseId = e.getCourse().getId();
            List<Assignment> assignments = assignmentRepository
                    .findAllByCourse_Id(courseId, PageRequest.of(0, 20))
                    .getContent();
            for (Assignment a : assignments) {
                if (!a.getDueDate().isBefore(today)) {
                    deadlines.add(UpcomingDeadlineDto.builder()
                            .assignmentId(a.getId())
                            .courseId(courseId)
                            .courseCode(e.getCourse().getCourseCode())
                            .title(a.getTitle())
                            .dueDate(a.getDueDate())
                            .build());
                }
            }
        }
        deadlines.sort(Comparator.comparing(UpcomingDeadlineDto::getDueDate));
        if (deadlines.size() > UPCOMING_DEADLINES_LIMIT) {
            deadlines = deadlines.subList(0, UPCOMING_DEADLINES_LIMIT);
        }

        List<RecentGradeDto> recentGrades = new ArrayList<>();
        List<Enrollment> enrollmentsForGrades = enrollmentRepository
                .findAllByStudent_StudentId(student.getStudentId(), PageRequest.of(0, ENROLLMENTS_FOR_GRADES))
                .getContent();
        for (Enrollment e : enrollmentsForGrades) {
            List<Grade> grades = gradeRepository.findAllByEnrollment_Id(e.getId(), PageRequest.of(0, 5)).getContent();
            for (Grade g : grades) {
                recentGrades.add(RecentGradeDto.builder()
                        .gradeId(g.getId())
                        .assignmentId(g.getAssignment().getId())
                        .assignmentTitle(g.getAssignment().getTitle())
                        .courseCode(e.getCourse().getCourseCode())
                        .pointsEarned(g.getScore())
                        .maxPoints(g.getAssignment().getMaxPoints())
                        .gradedAt(g.getGradedAt())
                        .build());
            }
        }
        recentGrades.sort(Comparator.comparing(RecentGradeDto::getGradedAt).reversed());
        if (recentGrades.size() > RECENT_GRADES_LIMIT) {
            recentGrades = recentGrades.subList(0, RECENT_GRADES_LIMIT);
        }

        AcademicProgressDto progress = AcademicProgressDto.builder()
                .totalCreditsEarned(student.getTotalCreditsEarned() != null ? student.getTotalCreditsEarned() : 0)
                .gpa(student.getGpa() != null ? student.getGpa() : BigDecimal.ZERO)
                .currentEnrollmentCount(activeEnrollments.size())
                .build();

        return StudentDashboardResponse.builder()
                .currentEnrollments(enrollmentSummaries)
                .upcomingDeadlines(deadlines)
                .recentGrades(recentGrades)
                .academicProgress(progress)
                .build();
    }

    @Transactional(readOnly = true)
    public InstructorDashboardResponse getInstructorDashboard() {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        var instructor = instructorRepository.findById(userId)
                .orElseThrow(() -> new ForbiddenException("Only instructors can access the instructor dashboard"));

        List<Course> courses = courseRepository
                .findAllByInstructor_InstructorId(instructor.getInstructorId(), PageRequest.of(0, 50))
                .getContent();

        List<CourseSummaryDto> courseSummaries = courses.stream()
                .map(c -> CourseSummaryDto.builder()
                        .courseId(c.getId())
                        .courseCode(c.getCourseCode())
                        .title(c.getTitle())
                        .status(c.getStatus())
                        .build())
                .collect(Collectors.toList());

        List<AssignmentPendingDto> pendingList = new ArrayList<>();
        for (Course c : courses) {
            List<Assignment> assignments = assignmentRepository
                    .findAllByCourse_Id(c.getId(), PageRequest.of(0, 50))
                    .getContent();
            for (Assignment a : assignments) {
                long count = submissionRepository.countByAssignment_Id(a.getId());
                pendingList.add(AssignmentPendingDto.builder()
                        .assignmentId(a.getId())
                        .courseId(c.getId())
                        .courseCode(c.getCourseCode())
                        .title(a.getTitle())
                        .dueDate(a.getDueDate())
                        .pendingSubmissionCount(count)
                        .build());
            }
        }

        List<CourseReviewSummaryDto> reviewSummaries = new ArrayList<>();
        for (Course c : courses) {
            List<Review> reviews = reviewRepository.findAllByCourse_Id(c.getId(), PageRequest.of(0, 500)).getContent();
            if (reviews.isEmpty()) {
                reviewSummaries.add(CourseReviewSummaryDto.builder()
                        .courseId(c.getId())
                        .courseCode(c.getCourseCode())
                        .courseTitle(c.getTitle())
                        .averageRating(0.0)
                        .reviewCount(0L)
                        .build());
            } else {
                double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
                reviewSummaries.add(CourseReviewSummaryDto.builder()
                        .courseId(c.getId())
                        .courseCode(c.getCourseCode())
                        .courseTitle(c.getTitle())
                        .averageRating(Math.round(avg * 100.0) / 100.0)
                        .reviewCount(reviews.size())
                        .build());
            }
        }

        return InstructorDashboardResponse.builder()
                .courses(courseSummaries)
                .assignmentsWithPendingSubmissions(pendingList)
                .courseReviewSummaries(reviewSummaries)
                .build();
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse getAdminDashboard() {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth != null && auth.getAuthorities() != null
                && auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (!isAdmin) {
            throw new ForbiddenException("Only admins can access the admin dashboard");
        }

        return AdminDashboardResponse.builder()
                .totalUsers(userRepository.count())
                .totalStudents(studentRepository.count())
                .totalInstructors(instructorRepository.count())
                .totalCourses(courseRepository.count())
                .totalEnrollments(enrollmentRepository.count())
                .build();
    }
}
