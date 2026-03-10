package com.scms.core.course.service;

import com.scms.common.exception.CourseHasEnrollmentsException;
import com.scms.common.exception.DuplicateCourseCodeException;
import com.scms.common.exception.ForbiddenException;
import com.scms.common.exception.ResourceNotFoundException;
import com.scms.core.course.domain.Course;
import com.scms.core.course.domain.CourseStatus;
import com.scms.core.course.dto.CourseCreateRequest;
import com.scms.core.course.repository.CourseRepository;
import com.scms.foundation.user.domain.Instructor;
import com.scms.foundation.user.repository.InstructorRepository;
import com.scms.foundation.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;
    @Mock
    private InstructorRepository instructorRepository;

    @InjectMocks
    private CourseService courseService;

    @Test
    void create_shouldRejectDuplicateCourseCode() {
        CourseCreateRequest request = new CourseCreateRequest();
        request.setCourseCode("CS101");
        request.setTitle("Intro");
        request.setCredits(3);
        request.setMaxCapacity(10);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(1L);
            when(instructorRepository.findById(1L)).thenReturn(Optional.of(new Instructor()));
            when(courseRepository.existsByCourseCode("CS101")).thenReturn(true);

            assertThrows(DuplicateCourseCodeException.class, () -> courseService.create(request));

            verify(courseRepository).existsByCourseCode("CS101");
            verify(courseRepository, never()).save(any(Course.class));
        }
    }

    @Test
    void publish_shouldThrowWhenCourseNotDraft() {
        Course course = new Course();
        course.setId(1L);
        course.setStatus(CourseStatus.PUBLISHED);
        Instructor instructor = new Instructor();
        instructor.setInstructorId(5L);
        course.setInstructor(instructor);

        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(5L);

            assertThrows(ForbiddenException.class, () -> courseService.publish(1L));
        }
    }

    @Test
    void delete_shouldThrowWhenCurrentEnrollmentGreaterThanZero() {
        Course course = new Course();
        course.setId(2L);
        course.setCurrentEnrollment(3);
        course.setStatus(CourseStatus.DRAFT);
        Instructor instructor = new Instructor();
        instructor.setInstructorId(7L);
        course.setInstructor(instructor);

        when(courseRepository.findById(2L)).thenReturn(Optional.of(course));

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(7L);

            assertThrows(CourseHasEnrollmentsException.class, () -> courseService.delete(2L));
        }
    }

    @Test
    void list_shouldUseStatusFilterWhenProvided() {
        Course c = new Course();
        c.setStatus(CourseStatus.PUBLISHED);
        Page<Course> page = new PageImpl<>(List.of(c), PageRequest.of(0, 10), 1);
        when(courseRepository.findAllByStatus(eq(CourseStatus.PUBLISHED), any())).thenReturn(page);

        CourseService service = new CourseService(courseRepository, instructorRepository);

        var response = service.list(PageRequest.of(0, 10), CourseStatus.PUBLISHED, null, null);

        assertEquals(1, response.getContent().size());
        assertEquals(CourseStatus.PUBLISHED, response.getContent().get(0).getStatus());
    }

    @Test
    void create_shouldThrowWhenUserNotAuthenticated() {
        CourseCreateRequest request = new CourseCreateRequest();
        request.setCourseCode("CS102");
        request.setTitle("Course");
        request.setCredits(3);
        request.setMaxCapacity(10);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(null);

            assertThrows(ForbiddenException.class, () -> courseService.create(request));
        }
    }

    @Test
    void publish_shouldThrowWhenCourseNotFound() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> courseService.publish(99L));
    }
}

