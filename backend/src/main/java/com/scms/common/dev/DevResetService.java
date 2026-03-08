package com.scms.common.dev;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dev-only: clears all table data in reverse dependency order for smoke tests.
 * Only active when spring.profiles.active=dev.
 */
@Service
@Profile("dev")
public class DevResetService {

    private final com.scms.experience.notification.repository.NotificationPreferenceRepository notificationPreferenceRepository;
    private final com.scms.experience.notification.repository.NotificationRepository notificationRepository;
    private final com.scms.experience.review.repository.ReviewRepository reviewRepository;
    private final com.scms.workflow.grade.repository.GradeRepository gradeRepository;
    private final com.scms.workflow.assignment.repository.AssignmentSubmissionRepository assignmentSubmissionRepository;
    private final com.scms.workflow.assignment.repository.AssignmentRepository assignmentRepository;
    private final com.scms.workflow.grade.repository.GradingCategoryRepository gradingCategoryRepository;
    private final com.scms.core.enrollment.repository.EnrollmentRepository enrollmentRepository;
    private final com.scms.core.course.repository.CoursePrerequisiteRepository coursePrerequisiteRepository;
    private final com.scms.core.course.repository.CourseRepository courseRepository;
    private final com.scms.foundation.auth.repository.RefreshTokenRepository refreshTokenRepository;
    private final com.scms.foundation.auth.repository.PasswordHistoryRepository passwordHistoryRepository;
    private final com.scms.foundation.user.repository.StudentRepository studentRepository;
    private final com.scms.foundation.user.repository.InstructorRepository instructorRepository;
    private final com.scms.foundation.user.repository.UserRepository userRepository;

    public DevResetService(
            com.scms.experience.notification.repository.NotificationPreferenceRepository notificationPreferenceRepository,
            com.scms.experience.notification.repository.NotificationRepository notificationRepository,
            com.scms.experience.review.repository.ReviewRepository reviewRepository,
            com.scms.workflow.grade.repository.GradeRepository gradeRepository,
            com.scms.workflow.assignment.repository.AssignmentSubmissionRepository assignmentSubmissionRepository,
            com.scms.workflow.assignment.repository.AssignmentRepository assignmentRepository,
            com.scms.workflow.grade.repository.GradingCategoryRepository gradingCategoryRepository,
            com.scms.core.enrollment.repository.EnrollmentRepository enrollmentRepository,
            com.scms.core.course.repository.CoursePrerequisiteRepository coursePrerequisiteRepository,
            com.scms.core.course.repository.CourseRepository courseRepository,
            com.scms.foundation.auth.repository.RefreshTokenRepository refreshTokenRepository,
            com.scms.foundation.auth.repository.PasswordHistoryRepository passwordHistoryRepository,
            com.scms.foundation.user.repository.StudentRepository studentRepository,
            com.scms.foundation.user.repository.InstructorRepository instructorRepository,
            com.scms.foundation.user.repository.UserRepository userRepository) {
        this.notificationPreferenceRepository = notificationPreferenceRepository;
        this.notificationRepository = notificationRepository;
        this.reviewRepository = reviewRepository;
        this.gradeRepository = gradeRepository;
        this.assignmentSubmissionRepository = assignmentSubmissionRepository;
        this.assignmentRepository = assignmentRepository;
        this.gradingCategoryRepository = gradingCategoryRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.coursePrerequisiteRepository = coursePrerequisiteRepository;
        this.courseRepository = courseRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordHistoryRepository = passwordHistoryRepository;
        this.studentRepository = studentRepository;
        this.instructorRepository = instructorRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void resetAllData() {
        // Experience (child tables first)
        notificationPreferenceRepository.deleteAll();
        notificationRepository.deleteAll();
        reviewRepository.deleteAll();
        // Workflow
        gradeRepository.deleteAll();
        assignmentSubmissionRepository.deleteAll();
        assignmentRepository.deleteAll();
        gradingCategoryRepository.deleteAll();
        // Core
        enrollmentRepository.deleteAll();
        coursePrerequisiteRepository.deleteAll();
        courseRepository.deleteAll();
        // Foundation
        refreshTokenRepository.deleteAll();
        passwordHistoryRepository.deleteAll();
        studentRepository.deleteAll();
        instructorRepository.deleteAll();
        userRepository.deleteAll();
    }
}
