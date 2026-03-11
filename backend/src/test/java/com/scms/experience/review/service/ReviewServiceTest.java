package com.scms.experience.review.service;

import com.scms.common.exception.CourseNotCompletedException;
import com.scms.common.exception.DuplicateReviewException;
import com.scms.common.exception.ForbiddenException;
import com.scms.common.exception.ResourceNotFoundException;
import com.scms.core.course.domain.Course;
import com.scms.core.course.repository.CourseRepository;
import com.scms.core.enrollment.domain.EnrollmentStatus;
import com.scms.core.enrollment.repository.EnrollmentRepository;
import com.scms.experience.review.domain.Review;
import com.scms.experience.review.dto.ReviewCreateRequest;
import com.scms.experience.review.repository.ReviewRepository;
import com.scms.foundation.user.domain.Student;
import com.scms.foundation.user.repository.StudentRepository;
import com.scms.foundation.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private ReviewService reviewService;

    @Test
    void create_shouldThrowWhenNotAuthenticated() {
        ReviewCreateRequest request = new ReviewCreateRequest(1L, 5, null);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(null);

            assertThrows(ForbiddenException.class, () -> reviewService.create(request));
        }
    }

    @Test
    void create_shouldThrowWhenCourseNotCompleted() {
        ReviewCreateRequest request = new ReviewCreateRequest(2L, 4, null);

        Student student = new Student();
        student.setStudentId(10L);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(10L);

            when(studentRepository.findById(10L)).thenReturn(Optional.of(student));
            when(enrollmentRepository.existsByStudent_StudentIdAndCourse_IdAndStatus(
                    10L, 2L, EnrollmentStatus.COMPLETED)).thenReturn(false);

            assertThrows(CourseNotCompletedException.class, () -> reviewService.create(request));
        }
    }

    @Test
    void create_shouldThrowWhenDuplicateReviewExists() {
        ReviewCreateRequest request = new ReviewCreateRequest(3L, 4, null);

        Student student = new Student();
        student.setStudentId(20L);

        Course course = new Course();
        course.setId(3L);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(20L);

            when(studentRepository.findById(20L)).thenReturn(Optional.of(student));
            when(enrollmentRepository.existsByStudent_StudentIdAndCourse_IdAndStatus(
                    20L, 3L, EnrollmentStatus.COMPLETED)).thenReturn(true);
            when(reviewRepository.existsByStudent_StudentIdAndCourse_Id(20L, 3L)).thenReturn(true);

            assertThrows(DuplicateReviewException.class, () -> reviewService.create(request));
        }
    }

    @Test
    void delete_shouldThrowWhenReviewNotFound() {
        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(1L);

            when(reviewRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> reviewService.delete(99L));
        }
    }
}

