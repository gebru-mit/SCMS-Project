package com.scms.core.enrollment.service;

import com.scms.common.exception.CapacityExceededException;
import com.scms.common.exception.DuplicateEnrollmentException;
import com.scms.common.exception.ForbiddenException;
import com.scms.common.exception.PrerequisitesNotMetException;
import com.scms.common.exception.ResourceNotFoundException;
import com.scms.core.course.domain.Course;
import com.scms.core.course.domain.CoursePrerequisite;
import com.scms.core.course.repository.CoursePrerequisiteRepository;
import com.scms.core.course.repository.CourseRepository;
import com.scms.core.enrollment.domain.Enrollment;
import com.scms.core.enrollment.domain.EnrollmentStatus;
import com.scms.core.enrollment.dto.EnrollRequest;
import com.scms.core.enrollment.repository.EnrollmentRepository;
import com.scms.foundation.user.domain.Student;
import com.scms.foundation.user.repository.StudentRepository;
import com.scms.foundation.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private CoursePrerequisiteRepository coursePrerequisiteRepository;
    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private EnrollmentService enrollmentService;

    @Test
    void enroll_shouldThrowWhenNotAuthenticated() {
        EnrollRequest request = new EnrollRequest();
        request.setCourseId(1L);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(null);

            assertThrows(ForbiddenException.class, () -> enrollmentService.enroll(request));
        }
    }

    @Test
    void enroll_shouldThrowWhenCourseIsFull() {
        EnrollRequest request = new EnrollRequest();
        request.setCourseId(1L);

        Student student = new Student();
        student.setStudentId(10L);

        Course course = new Course();
        course.setId(1L);
        course.setMaxCapacity(1);
        course.setCurrentEnrollment(1);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(10L);

            when(studentRepository.findById(10L)).thenReturn(Optional.of(student));
            when(courseRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(course));
            when(enrollmentRepository.existsByStudent_StudentIdAndCourse_Id(10L, 1L)).thenReturn(false);
            when(coursePrerequisiteRepository.findByCourse_Id(1L)).thenReturn(List.of());

            assertThrows(CapacityExceededException.class, () -> enrollmentService.enroll(request));
        }
    }

    @Test
    void enroll_shouldThrowWhenPrerequisitesNotMet() {
        EnrollRequest request = new EnrollRequest();
        request.setCourseId(2L);

        Student student = new Student();
        student.setStudentId(20L);

        Course course = new Course();
        course.setId(2L);
        course.setMaxCapacity(5);
        course.setCurrentEnrollment(0);

        Course prereqCourse = new Course();
        prereqCourse.setId(3L);
        CoursePrerequisite prereq = new CoursePrerequisite();
        prereq.setPrerequisiteCourse(prereqCourse);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(20L);

            when(studentRepository.findById(20L)).thenReturn(Optional.of(student));
            when(courseRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(course));
            when(enrollmentRepository.existsByStudent_StudentIdAndCourse_Id(20L, 2L)).thenReturn(false);
            when(coursePrerequisiteRepository.findByCourse_Id(2L)).thenReturn(List.of(prereq));
            when(enrollmentRepository.existsByStudent_StudentIdAndCourse_IdAndStatus(
                    20L, 3L, EnrollmentStatus.COMPLETED)).thenReturn(false);

            assertThrows(PrerequisitesNotMetException.class, () -> enrollmentService.enroll(request));
        }
    }

    @Test
    void enroll_shouldThrowWhenDuplicateEnrollment() {
        EnrollRequest request = new EnrollRequest();
        request.setCourseId(5L);

        Student student = new Student();
        student.setStudentId(30L);

        Course course = new Course();
        course.setId(5L);
        course.setMaxCapacity(10);
        course.setCurrentEnrollment(0);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(30L);

            when(studentRepository.findById(30L)).thenReturn(Optional.of(student));
            when(courseRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(course));
            when(enrollmentRepository.existsByStudent_StudentIdAndCourse_Id(30L, 5L)).thenReturn(true);

            assertThrows(DuplicateEnrollmentException.class, () -> enrollmentService.enroll(request));
        }
    }

    @Test
    void withdraw_shouldThrowWhenAlreadyWithdrawn() {
        Enrollment enrollment = new Enrollment();
        enrollment.setId(1L);
        enrollment.setStatus(EnrollmentStatus.WITHDRAWN);
        Student student = new Student();
        student.setStudentId(40L);
        enrollment.setStudent(student);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(40L);

            when(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrollment));

            assertThrows(ForbiddenException.class, () -> enrollmentService.withdraw(1L));
        }
    }

    @Test
    void withdraw_shouldThrowWhenEnrollmentNotFound() {
        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(1L);

            when(enrollmentRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> enrollmentService.withdraw(99L));
        }
    }
}

