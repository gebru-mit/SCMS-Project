package com.scms.core.course.service;

import com.scms.common.exception.CourseHasEnrollmentsException;
import com.scms.common.exception.DuplicateCourseCodeException;
import com.scms.common.exception.ForbiddenException;
import com.scms.common.exception.ResourceNotFoundException;
import com.scms.core.course.domain.Course;
import com.scms.core.course.domain.CourseStatus;
import com.scms.core.course.dto.CourseCreateRequest;
import com.scms.core.course.dto.CoursePageResponse;
import com.scms.core.course.dto.CourseResponse;
import com.scms.core.course.dto.CourseSummaryResponse;
import com.scms.core.course.dto.CourseUpdateRequest;
import com.scms.core.course.repository.CourseRepository;
import com.scms.foundation.user.domain.Instructor;
import com.scms.foundation.user.repository.InstructorRepository;
import com.scms.foundation.user.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final InstructorRepository instructorRepository;

    public CourseService(CourseRepository courseRepository, InstructorRepository instructorRepository) {
        this.courseRepository = courseRepository;
        this.instructorRepository = instructorRepository;
    }

    @Transactional
    public CourseResponse create(CourseCreateRequest request) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        Instructor instructor = instructorRepository.findById(userId)
                .orElseThrow(() -> new ForbiddenException("Only instructors can create courses"));
        if (courseRepository.existsByCourseCode(request.getCourseCode().trim())) {
            throw new DuplicateCourseCodeException("Course code already exists: " + request.getCourseCode());
        }
        Course course = new Course();
        course.setCourseCode(request.getCourseCode().trim());
        course.setTitle(request.getTitle().trim());
        course.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        course.setCredits(request.getCredits());
        course.setDepartment(request.getDepartment() != null ? request.getDepartment().trim() : null);
        course.setLevel(request.getLevel() != null ? request.getLevel().trim() : null);
        course.setMaxCapacity(request.getMaxCapacity());
        course.setCurrentEnrollment(0);
        course.setStatus(CourseStatus.DRAFT);
        course.setInstructor(instructor);
        course = courseRepository.save(course);
        return toResponse(course);
    }

    @Transactional
    public CourseResponse update(Long courseId, CourseUpdateRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        ensureInstructorOwnsCourse(course);
        if (request.getTitle() != null) {
            course.setTitle(request.getTitle().trim());
        }
        if (request.getDescription() != null) {
            course.setDescription(request.getDescription().trim().isEmpty() ? null : request.getDescription().trim());
        }
        if (request.getCredits() != null) {
            course.setCredits(request.getCredits());
        }
        if (request.getDepartment() != null) {
            course.setDepartment(request.getDepartment().trim().isEmpty() ? null : request.getDepartment().trim());
        }
        if (request.getLevel() != null) {
            course.setLevel(request.getLevel().trim().isEmpty() ? null : request.getLevel().trim());
        }
        if (request.getMaxCapacity() != null) {
            course.setMaxCapacity(request.getMaxCapacity());
        }
        course = courseRepository.save(course);
        return toResponse(course);
    }

    @Transactional
    public CourseResponse publish(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        ensureInstructorOwnsCourse(course);
        if (course.getStatus() != CourseStatus.DRAFT) {
            throw new ForbiddenException("Only draft courses can be published");
        }
        course.setStatus(CourseStatus.PUBLISHED);
        course = courseRepository.save(course);
        return toResponse(course);
    }

    @Transactional
    public CourseResponse unpublish(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        ensureInstructorOwnsCourse(course);
        if (course.getStatus() != CourseStatus.PUBLISHED) {
            throw new ForbiddenException("Only published courses can be unpublished");
        }
        course.setStatus(CourseStatus.DRAFT);
        course = courseRepository.save(course);
        return toResponse(course);
    }

    @Transactional(readOnly = true)
    public CourseResponse getById(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        return toResponse(course);
    }

    @Transactional(readOnly = true)
    public CoursePageResponse list(Pageable pageable, CourseStatus status, String department, Long instructorId) {
        Page<Course> page;
        if (status != null) {
            page = courseRepository.findAllByStatus(status, pageable);
        } else if (department != null) {
            page = courseRepository.findAllByDepartment(department, pageable);
        } else if (instructorId != null) {
            page = courseRepository.findAllByInstructor_InstructorId(instructorId, pageable);
        } else {
            page = courseRepository.findAll(pageable);
        }
        return toPageResponse(page);
    }

    @Transactional
    public void delete(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        ensureInstructorOwnsCourse(course);
        if (course.getCurrentEnrollment() != null && course.getCurrentEnrollment() > 0) {
            throw new CourseHasEnrollmentsException("Cannot delete course with enrolled students");
        }
        courseRepository.delete(course);
    }

    private void ensureInstructorOwnsCourse(Course course) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        if (course.getInstructor() == null || !course.getInstructor().getInstructorId().equals(userId)) {
            throw new ForbiddenException("You can only modify your own course");
        }
    }

    private CourseResponse toResponse(Course course) {
        String instructorName = null;
        Long instructorId = null;
        if (course.getInstructor() != null) {
            instructorId = course.getInstructor().getInstructorId();
            var user = course.getInstructor().getUser();
            if (user != null) {
                instructorName = user.getFirstName() + " " + user.getLastName();
            }
        }
        return CourseResponse.builder()
                .id(course.getId())
                .courseCode(course.getCourseCode())
                .title(course.getTitle())
                .description(course.getDescription())
                .credits(course.getCredits())
                .department(course.getDepartment())
                .level(course.getLevel())
                .maxCapacity(course.getMaxCapacity())
                .currentEnrollment(course.getCurrentEnrollment() != null ? course.getCurrentEnrollment() : 0)
                .status(course.getStatus())
                .instructorId(instructorId)
                .instructorName(instructorName)
                .createdAt(course.getCreatedAt())
                .build();
    }

    private CourseSummaryResponse toSummary(Course course) {
        String instructorName = null;
        Long instructorId = null;
        if (course.getInstructor() != null) {
            instructorId = course.getInstructor().getInstructorId();
            var user = course.getInstructor().getUser();
            if (user != null) {
                instructorName = user.getFirstName() + " " + user.getLastName();
            }
        }
        return CourseSummaryResponse.builder()
                .id(course.getId())
                .courseCode(course.getCourseCode())
                .title(course.getTitle())
                .credits(course.getCredits())
                .department(course.getDepartment())
                .status(course.getStatus())
                .maxCapacity(course.getMaxCapacity())
                .currentEnrollment(course.getCurrentEnrollment() != null ? course.getCurrentEnrollment() : 0)
                .instructorId(instructorId)
                .instructorName(instructorName)
                .build();
    }

    private CoursePageResponse toPageResponse(Page<Course> page) {
        return new CoursePageResponse(
                page.getContent().stream().map(this::toSummary).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
