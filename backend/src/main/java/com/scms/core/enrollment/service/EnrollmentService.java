package com.scms.core.enrollment.service;

import com.scms.common.exception.CapacityExceededException;
import com.scms.common.exception.DuplicateEnrollmentException;
import com.scms.common.exception.ForbiddenException;
import com.scms.common.exception.PrerequisitesNotMetException;
import com.scms.common.exception.ResourceNotFoundException;
import com.scms.core.course.domain.Course;
import com.scms.core.course.domain.CoursePrerequisite;
import com.scms.core.course.repository.CourseRepository;
import com.scms.core.course.repository.CoursePrerequisiteRepository;
import com.scms.core.enrollment.domain.Enrollment;
import com.scms.core.enrollment.domain.EnrollmentStatus;
import com.scms.core.enrollment.dto.EnrollRequest;
import com.scms.core.enrollment.dto.EnrollmentPageResponse;
import com.scms.core.enrollment.dto.EnrollmentResponse;
import com.scms.core.enrollment.repository.EnrollmentRepository;
import com.scms.foundation.user.domain.Student;
import com.scms.foundation.user.repository.StudentRepository;
import com.scms.foundation.user.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final CoursePrerequisiteRepository coursePrerequisiteRepository;
    private final StudentRepository studentRepository;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            CourseRepository courseRepository,
            CoursePrerequisiteRepository coursePrerequisiteRepository,
            StudentRepository studentRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.coursePrerequisiteRepository = coursePrerequisiteRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional
    public EnrollmentResponse enroll(EnrollRequest request) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        Student student = studentRepository.findById(userId)
                .orElseThrow(() -> new ForbiddenException("Only students can enroll in courses"));

        Long courseId = request.getCourseId();
        Course course = courseRepository.findByIdForUpdate(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        if (enrollmentRepository.existsByStudent_StudentIdAndCourse_Id(student.getStudentId(), courseId)) {
            throw new DuplicateEnrollmentException("Already enrolled in this course");
        }

        List<CoursePrerequisite> prerequisites = coursePrerequisiteRepository.findByCourse_Id(courseId);
        for (CoursePrerequisite prereq : prerequisites) {
            Long prereqCourseId = prereq.getPrerequisiteCourse().getId();
            if (!enrollmentRepository.existsByStudent_StudentIdAndCourse_IdAndStatus(
                    student.getStudentId(), prereqCourseId, EnrollmentStatus.COMPLETED)) {
                throw new PrerequisitesNotMetException(
                        "Prerequisites not met: must complete required course(s) before enrolling");
            }
        }

        int current = course.getCurrentEnrollment() != null ? course.getCurrentEnrollment() : 0;
        if (current >= course.getMaxCapacity()) {
            throw new CapacityExceededException("Course is full");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setStatus(EnrollmentStatus.ENROLLED);
        enrollment.setEnrollmentDate(LocalDate.now());
        enrollment = enrollmentRepository.save(enrollment);

        course.setCurrentEnrollment(current + 1);
        courseRepository.save(course);

        return toResponse(enrollment);
    }

    @Transactional
    public void withdraw(Long enrollmentId) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));
        if (!enrollment.getStudent().getStudentId().equals(userId)) {
            throw new ForbiddenException("You can only withdraw your own enrollment");
        }
        if (enrollment.getStatus() == EnrollmentStatus.WITHDRAWN) {
            throw new ForbiddenException("Enrollment already withdrawn");
        }

        enrollment.setStatus(EnrollmentStatus.WITHDRAWN);
        enrollmentRepository.save(enrollment);

        Course course = enrollment.getCourse();
        int current = course.getCurrentEnrollment() != null ? course.getCurrentEnrollment() : 0;
        if (current > 0) {
            course.setCurrentEnrollment(current - 1);
            courseRepository.save(course);
        }
    }

    @Transactional(readOnly = true)
    public EnrollmentPageResponse listMyEnrollments(Pageable pageable) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        Student student = studentRepository.findById(userId)
                .orElseThrow(() -> new ForbiddenException("Only students have enrollments"));
        Page<Enrollment> page = enrollmentRepository.findAllByStudent_StudentId(student.getStudentId(), pageable);
        return new EnrollmentPageResponse(
                page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }

    @Transactional(readOnly = true)
    public EnrollmentResponse getById(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));
        Long userId = UserService.getCurrentUserId();
        if (userId != null && enrollment.getStudent().getStudentId().equals(userId)) {
            return toResponse(enrollment);
        }
        throw new ResourceNotFoundException("Enrollment not found");
    }

    private EnrollmentResponse toResponse(Enrollment enrollment) {
        Course course = enrollment.getCourse();
        return EnrollmentResponse.builder()
                .id(enrollment.getId())
                .studentId(enrollment.getStudent().getStudentId())
                .courseId(course.getId())
                .courseCode(course.getCourseCode())
                .courseTitle(course.getTitle())
                .status(enrollment.getStatus())
                .enrollmentDate(enrollment.getEnrollmentDate())
                .build();
    }
}
