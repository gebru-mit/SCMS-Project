package com.scms.workflow.grade.service;

import com.scms.common.exception.DuplicateGradeException;
import com.scms.common.exception.ForbiddenException;
import com.scms.common.exception.ResourceNotFoundException;
import com.scms.core.course.domain.Course;
import com.scms.core.enrollment.domain.Enrollment;
import com.scms.core.enrollment.domain.EnrollmentStatus;
import com.scms.core.enrollment.repository.EnrollmentRepository;
import com.scms.foundation.user.repository.InstructorRepository;
import com.scms.foundation.user.service.UserService;
import com.scms.workflow.assignment.domain.Assignment;
import com.scms.workflow.assignment.repository.AssignmentRepository;
import com.scms.workflow.grade.domain.Grade;
import com.scms.workflow.grade.dto.GradeCreateRequest;
import com.scms.workflow.grade.repository.GradeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GradeServiceTest {

    @Mock
    private GradeRepository gradeRepository;
    @Mock
    private com.scms.workflow.grade.repository.GradingCategoryRepository gradingCategoryRepository;
    @Mock
    private AssignmentRepository assignmentRepository;
    @Mock
    private com.scms.core.course.repository.CourseRepository courseRepository;
    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private InstructorRepository instructorRepository;
    @Mock
    private com.scms.foundation.user.repository.StudentRepository studentRepository;

    @InjectMocks
    private GradeService gradeService;

    @Test
    void create_shouldThrowWhenNotInstructor() {
        GradeCreateRequest request = GradeCreateRequest.builder()
                .enrollmentId(1L)
                .assignmentId(2L)
                .score(BigDecimal.TEN)
                .build();

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(1L);

            when(instructorRepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(ForbiddenException.class, () -> gradeService.create(request));
        }
    }

    @Test
    void create_shouldThrowWhenDuplicateGradeExists() {
        GradeCreateRequest request = GradeCreateRequest.builder()
                .enrollmentId(1L)
                .assignmentId(2L)
                .score(BigDecimal.TEN)
                .build();

        Enrollment enrollment = new Enrollment();
        enrollment.setId(1L);
        enrollment.setStatus(EnrollmentStatus.ENROLLED);
        Course course = new Course();
        course.setId(100L);
        com.scms.foundation.user.domain.Instructor instructorEntity =
                new com.scms.foundation.user.domain.Instructor();
        instructorEntity.setInstructorId(5L);
        course.setInstructor(instructorEntity);
        enrollment.setCourse(course);

        Assignment assignment = new Assignment();
        assignment.setId(2L);
        assignment.setCourse(course);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(5L);

            com.scms.foundation.user.domain.Instructor instructor =
                    new com.scms.foundation.user.domain.Instructor();
            instructor.setInstructorId(5L);
            when(instructorRepository.findById(5L)).thenReturn(Optional.of(instructor));
            when(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrollment));
            when(assignmentRepository.findById(2L)).thenReturn(Optional.of(assignment));
            when(gradeRepository.findByEnrollment_IdAndAssignment_Id(1L, 2L)).thenReturn(Optional.of(new Grade()));

            assertThrows(DuplicateGradeException.class, () -> gradeService.create(request));
        }
    }

    @Test
    void getById_shouldThrowWhenGradeNotFound() {
        when(gradeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> gradeService.getById(99L));
    }

    @Test
    void getWeightedSummary_shouldHandleNoGrades() {
        Enrollment enrollment = new Enrollment();
        enrollment.setId(3L);
        Course course = new Course();
        course.setId(4L);
        enrollment.setCourse(course);
        enrollment.setStatus(EnrollmentStatus.ENROLLED);
        com.scms.foundation.user.domain.Student student = new com.scms.foundation.user.domain.Student();
        student.setStudentId(10L);
        enrollment.setStudent(student);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(10L);

            when(enrollmentRepository.findById(3L)).thenReturn(Optional.of(enrollment));
            when(instructorRepository.findById(10L)).thenReturn(Optional.empty());
            when(gradeRepository.findAllByEnrollment_Id(eq(3L), any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of()));
            when(gradingCategoryRepository.findByCourse_IdOrderByDisplayOrderAsc(4L))
                    .thenReturn(List.of());

            var response = gradeService.getWeightedSummary(4L, 3L);

            assertNull(response.getWeightedAverage());
            assertEquals(0, response.getGradedCount());
        }
    }
}

