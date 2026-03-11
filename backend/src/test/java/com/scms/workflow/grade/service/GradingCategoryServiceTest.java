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
import com.scms.workflow.grade.repository.GradingCategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GradingCategoryServiceTest {

    @Mock
    private GradingCategoryRepository gradingCategoryRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private InstructorRepository instructorRepository;
    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private GradingCategoryService gradingCategoryService;

    @Test
    void create_shouldThrowWhenNotInstructor() {
        GradingCategoryCreateRequest request = GradingCategoryCreateRequest.builder()
                .courseId(1L)
                .name("Homework")
                .weightPercent(BigDecimal.TEN)
                .build();

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(1L);

            when(instructorRepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(ForbiddenException.class, () -> gradingCategoryService.create(request));
        }
    }

    @Test
    void listByCourse_shouldThrowWhenCourseNotAccessibleToStudent() {
        Course course = new Course();
        course.setId(2L);

        when(courseRepository.findById(2L)).thenReturn(Optional.of(course));

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(20L);

            when(instructorRepository.findById(20L)).thenReturn(Optional.empty());
            when(enrollmentRepository.existsByStudent_StudentIdAndCourse_IdAndStatus(
                    20L, 2L, EnrollmentStatus.ENROLLED)).thenReturn(false);

            assertThrows(ForbiddenException.class, () -> gradingCategoryService.listByCourse(2L));
        }
    }

    @Test
    void create_shouldThrowWhenCourseNotFound() {
        GradingCategoryCreateRequest request = GradingCategoryCreateRequest.builder()
                .courseId(99L)
                .name("Exams")
                .weightPercent(BigDecimal.TEN)
                .build();

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(5L);

            com.scms.foundation.user.domain.Instructor instructor =
                    new com.scms.foundation.user.domain.Instructor();
            instructor.setInstructorId(5L);
            when(instructorRepository.findById(5L)).thenReturn(Optional.of(instructor));
            when(courseRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> gradingCategoryService.create(request));
        }
    }

    @Test
    void listByCourse_shouldReturnCategoriesForInstructor() {
        Course course = new Course();
        course.setId(10L);
        com.scms.foundation.user.domain.Instructor instructor =
                new com.scms.foundation.user.domain.Instructor();
        instructor.setInstructorId(7L);
        course.setInstructor(instructor);

        when(courseRepository.findById(10L)).thenReturn(Optional.of(course));

        GradingCategory cat = new GradingCategory();
        cat.setCourse(course);
        when(gradingCategoryRepository.findByCourse_IdOrderByDisplayOrderAsc(10L))
                .thenReturn(List.of(cat));

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(7L);
            when(instructorRepository.findById(7L)).thenReturn(Optional.of(instructor));

            gradingCategoryService.listByCourse(10L);

            verify(gradingCategoryRepository).findByCourse_IdOrderByDisplayOrderAsc(10L);
        }
    }
}

