package com.scms.workflow.assignment.service;

import com.scms.common.exception.AssignmentHasSubmissionsException;
import com.scms.common.exception.ForbiddenException;
import com.scms.common.exception.LateSubmissionException;
import com.scms.common.exception.ResourceNotFoundException;
import com.scms.core.course.domain.Course;
import com.scms.core.course.repository.CourseRepository;
import com.scms.core.enrollment.domain.Enrollment;
import com.scms.core.enrollment.domain.EnrollmentStatus;
import com.scms.core.enrollment.repository.EnrollmentRepository;
import com.scms.foundation.user.domain.Instructor;
import com.scms.foundation.user.domain.Student;
import com.scms.foundation.user.repository.InstructorRepository;
import com.scms.foundation.user.repository.StudentRepository;
import com.scms.foundation.user.service.UserService;
import com.scms.workflow.assignment.domain.Assignment;
import com.scms.workflow.assignment.domain.AssignmentSubmission;
import com.scms.workflow.assignment.domain.SubmissionType;
import com.scms.workflow.assignment.dto.SubmissionCreateRequest;
import com.scms.workflow.assignment.repository.AssignmentRepository;
import com.scms.workflow.assignment.repository.AssignmentSubmissionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {

    @Mock
    private AssignmentRepository assignmentRepository;
    @Mock
    private AssignmentSubmissionRepository submissionRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private InstructorRepository instructorRepository;
    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private AssignmentService assignmentService;

    @Test
    void delete_shouldThrowWhenSubmissionsExist() {
        Assignment assignment = new Assignment();
        assignment.setId(1L);
        Course course = new Course();
        Instructor instructor = new Instructor();
        instructor.setInstructorId(5L);
        course.setInstructor(instructor);
        assignment.setCourse(course);

        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));
        when(submissionRepository.countByAssignment_Id(1L)).thenReturn(2L);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(5L);

            assertThrows(AssignmentHasSubmissionsException.class, () -> assignmentService.delete(1L));
        }
    }

    @Test
    void submit_shouldThrowWhenPastDueDate() {
        Assignment assignment = new Assignment();
        assignment.setId(1L);
        Course course = new Course();
        course.setId(10L);
        assignment.setCourse(course);
        assignment.setDueDate(LocalDate.now().minusDays(1));
        assignment.setSubmissionType(SubmissionType.TEXT);

        Student student = new Student();
        student.setStudentId(20L);

        Enrollment enrollment = new Enrollment();
        enrollment.setStatus(EnrollmentStatus.ENROLLED);
        enrollment.setStudent(student);
        enrollment.setCourse(course);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(20L);

            when(studentRepository.findById(20L)).thenReturn(Optional.of(student));
            when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));
            when(enrollmentRepository.findByStudent_StudentIdAndCourse_Id(20L, 10L))
                    .thenReturn(Optional.of(enrollment));

            SubmissionCreateRequest request = SubmissionCreateRequest.builder()
                    .contentText("Answer")
                    .build();

            assertThrows(LateSubmissionException.class, () -> assignmentService.submit(1L, request));
        }
    }

    @Test
    void listSubmissionsByAssignment_shouldRestrictStudentToOwnSubmissions() {
        Assignment assignment = new Assignment();
        assignment.setId(1L);
        Course course = new Course();
        course.setId(10L);
        assignment.setCourse(course);

        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));

        Student student = new Student();
        student.setStudentId(30L);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(30L);

            when(studentRepository.findById(30L)).thenReturn(Optional.of(student));
            when(enrollmentRepository.existsByStudent_StudentIdAndCourse_IdAndStatus(
                    30L, 10L, EnrollmentStatus.ENROLLED)).thenReturn(true);

            AssignmentSubmission submission = new AssignmentSubmission();
            submission.setAssignment(assignment);
            Enrollment submissionEnrollment = new Enrollment();
            submissionEnrollment.setId(123L);
            Student submissionStudent = new Student();
            submissionStudent.setStudentId(30L);
            submissionEnrollment.setStudent(submissionStudent);
            submission.setEnrollment(submissionEnrollment);
            Page<AssignmentSubmission> page = new PageImpl<>(List.of(submission), PageRequest.of(0, 10), 1);
            when(submissionRepository.findAllByAssignment_IdAndEnrollment_Student_StudentId(
                    1L, 30L, PageRequest.of(0, 10)))
                    .thenReturn(page);

            assignmentService.listSubmissionsByAssignment(1L, PageRequest.of(0, 10));

            verify(submissionRepository)
                    .findAllByAssignment_IdAndEnrollment_Student_StudentId(1L, 30L, PageRequest.of(0, 10));
        }
    }

    @Test
    void submit_shouldThrowWhenNotEnrolled() {
        Assignment assignment = new Assignment();
        assignment.setId(2L);
        Course course = new Course();
        course.setId(200L);
        assignment.setCourse(course);
        assignment.setDueDate(LocalDate.now().plusDays(1));
        assignment.setSubmissionType(SubmissionType.TEXT);

        Student student = new Student();
        student.setStudentId(40L);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(40L);

            when(studentRepository.findById(40L)).thenReturn(Optional.of(student));
            when(assignmentRepository.findById(2L)).thenReturn(Optional.of(assignment));
            when(enrollmentRepository.findByStudent_StudentIdAndCourse_Id(40L, 200L))
                    .thenReturn(Optional.empty());

            SubmissionCreateRequest request = SubmissionCreateRequest.builder()
                    .contentText("Answer")
                    .build();

            assertThrows(ForbiddenException.class, () -> assignmentService.submit(2L, request));
        }
    }

    @Test
    void getById_shouldThrowWhenAssignmentNotFound() {
        when(assignmentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> assignmentService.getById(999L));
    }
}

