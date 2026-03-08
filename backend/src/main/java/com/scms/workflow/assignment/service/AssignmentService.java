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
import com.scms.workflow.assignment.dto.AssignmentCreateRequest;
import com.scms.workflow.assignment.dto.AssignmentPageResponse;
import com.scms.workflow.assignment.dto.AssignmentResponse;
import com.scms.workflow.assignment.dto.AssignmentSummaryResponse;
import com.scms.workflow.assignment.dto.AssignmentUpdateRequest;
import com.scms.workflow.assignment.dto.SubmissionCreateRequest;
import com.scms.workflow.assignment.dto.SubmissionPageResponse;
import com.scms.workflow.assignment.dto.SubmissionResponse;
import com.scms.workflow.assignment.repository.AssignmentRepository;
import com.scms.workflow.assignment.repository.AssignmentSubmissionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final InstructorRepository instructorRepository;
    private final StudentRepository studentRepository;

    public AssignmentService(
            AssignmentRepository assignmentRepository,
            AssignmentSubmissionRepository submissionRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository,
            InstructorRepository instructorRepository,
            StudentRepository studentRepository) {
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.instructorRepository = instructorRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional
    public AssignmentResponse create(AssignmentCreateRequest request) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        Instructor instructor = instructorRepository.findById(userId)
                .orElseThrow(() -> new ForbiddenException("Only instructors can create assignments"));
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        ensureInstructorOwnsCourse(course, userId);

        Assignment assignment = new Assignment();
        assignment.setCourse(course);
        assignment.setTitle(request.getTitle().trim());
        assignment.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        assignment.setDueDate(request.getDueDate());
        assignment.setMaxPoints(request.getMaxPoints());
        assignment.setSubmissionType(request.getSubmissionType());
        assignment = assignmentRepository.save(assignment);
        return toAssignmentResponse(assignment);
    }

    @Transactional
    public AssignmentResponse update(Long assignmentId, AssignmentUpdateRequest request) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
        ensureInstructorOwnsCourse(assignment.getCourse(), UserService.getCurrentUserId());

        if (request.getTitle() != null) {
            assignment.setTitle(request.getTitle().trim());
        }
        if (request.getDescription() != null) {
            assignment.setDescription(request.getDescription().trim().isEmpty() ? null : request.getDescription().trim());
        }
        if (request.getDueDate() != null) {
            assignment.setDueDate(request.getDueDate());
        }
        if (request.getMaxPoints() != null) {
            assignment.setMaxPoints(request.getMaxPoints());
        }
        if (request.getSubmissionType() != null) {
            assignment.setSubmissionType(request.getSubmissionType());
        }
        assignment = assignmentRepository.save(assignment);
        return toAssignmentResponse(assignment);
    }

    @Transactional
    public void delete(Long assignmentId) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
        ensureInstructorOwnsCourse(assignment.getCourse(), UserService.getCurrentUserId());
        if (submissionRepository.countByAssignment_Id(assignmentId) > 0) {
            throw new AssignmentHasSubmissionsException("Cannot delete assignment that has submissions");
        }
        assignmentRepository.delete(assignment);
    }

    @Transactional(readOnly = true)
    public AssignmentResponse getById(Long assignmentId) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
        ensureCanAccessAssignment(assignment);
        return toAssignmentResponse(assignment);
    }

    @Transactional(readOnly = true)
    public AssignmentPageResponse listByCourse(Long courseId, Pageable pageable) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        ensureCanAccessCourse(course);
        Page<Assignment> page = assignmentRepository.findAllByCourse_Id(courseId, pageable);
        return new AssignmentPageResponse(
                page.getContent().stream().map(this::toSummary).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }

    @Transactional
    public SubmissionResponse submit(Long assignmentId, SubmissionCreateRequest request) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        Student student = studentRepository.findById(userId)
                .orElseThrow(() -> new ForbiddenException("Only students can submit assignments"));
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
        Course course = assignment.getCourse();
        Enrollment enrollment = enrollmentRepository.findByStudent_StudentIdAndCourse_Id(student.getStudentId(), course.getId())
                .orElseThrow(() -> new ForbiddenException("You must be enrolled in this course to submit"));
        if (enrollment.getStatus() != EnrollmentStatus.ENROLLED) {
            throw new ForbiddenException("Only active enrollments can submit");
        }

        LocalDate today = LocalDate.now();
        if (today.isAfter(assignment.getDueDate())) {
            throw new LateSubmissionException("Submission deadline has passed. Late submissions are not accepted.");
        }

        validateSubmissionContent(assignment.getSubmissionType(), request);

        AssignmentSubmission submission = new AssignmentSubmission();
        submission.setEnrollment(enrollment);
        submission.setAssignment(assignment);
        submission.setContentText(request.getContentText() != null ? request.getContentText().trim() : null);
        submission.setFileUrl(request.getFileUrl() != null ? request.getFileUrl().trim() : null);
        submission.setSubmissionUrl(request.getSubmissionUrl() != null ? request.getSubmissionUrl().trim() : null);
        submission.setSubmittedAt(LocalDateTime.now());
        submission = submissionRepository.save(submission);
        return toSubmissionResponse(submission);
    }

    @Transactional(readOnly = true)
    public SubmissionPageResponse listSubmissionsByAssignment(Long assignmentId, Pageable pageable) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }

        Page<AssignmentSubmission> page;
        if (instructorRepository.findById(userId).isPresent()) {
            ensureInstructorOwnsCourse(assignment.getCourse(), userId);
            page = submissionRepository.findAllByAssignment_Id(assignmentId, pageable);
        } else {
            Student student = studentRepository.findById(userId)
                    .orElseThrow(() -> new ForbiddenException("Access denied"));
            ensureStudentEnrolledInCourse(student.getStudentId(), assignment.getCourse().getId());
            page = submissionRepository.findAllByAssignment_IdAndEnrollment_Student_StudentId(assignmentId, student.getStudentId(), pageable);
        }
        return toSubmissionPageResponse(page);
    }

    @Transactional(readOnly = true)
    public SubmissionPageResponse listMySubmissions(Pageable pageable) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        Student student = studentRepository.findById(userId)
                .orElseThrow(() -> new ForbiddenException("Only students have submissions"));
        Page<AssignmentSubmission> page = submissionRepository.findAllByEnrollment_Student_StudentId(student.getStudentId(), pageable);
        return toSubmissionPageResponse(page);
    }

    private void ensureInstructorOwnsCourse(Course course, Long userId) {
        if (course.getInstructor() == null || !course.getInstructor().getInstructorId().equals(userId)) {
            throw new ForbiddenException("You can only modify assignments for your own course");
        }
    }

    private void ensureCanAccessAssignment(Assignment assignment) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        Course course = assignment.getCourse();
        if (instructorRepository.findById(userId).isPresent()) {
            ensureInstructorOwnsCourse(course, userId);
        } else {
            ensureStudentEnrolledInCourse(userId, course.getId());
        }
    }

    private void ensureCanAccessCourse(Course course) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        if (instructorRepository.findById(userId).isPresent()) {
            ensureInstructorOwnsCourse(course, userId);
        } else {
            ensureStudentEnrolledInCourse(userId, course.getId());
        }
    }

    private void ensureStudentEnrolledInCourse(Long studentId, Long courseId) {
        if (!enrollmentRepository.existsByStudent_StudentIdAndCourse_IdAndStatus(studentId, courseId, EnrollmentStatus.ENROLLED)) {
            throw new ForbiddenException("You do not have access to this course");
        }
    }

    private void validateSubmissionContent(SubmissionType type, SubmissionCreateRequest request) {
        switch (type) {
            case TEXT -> {
                if (request.getContentText() == null || request.getContentText().trim().isEmpty()) {
                    throw new ForbiddenException("Text submission requires content");
                }
            }
            case FILE -> {
                if (request.getFileUrl() == null || request.getFileUrl().trim().isEmpty()) {
                    throw new ForbiddenException("File submission requires file URL");
                }
            }
            case URL -> {
                if (request.getSubmissionUrl() == null || request.getSubmissionUrl().trim().isEmpty()) {
                    throw new ForbiddenException("URL submission requires submission URL");
                }
            }
            case NONE -> {
                // No content required
            }
        }
    }

    private AssignmentResponse toAssignmentResponse(Assignment a) {
        Course c = a.getCourse();
        return AssignmentResponse.builder()
                .id(a.getId())
                .courseId(c.getId())
                .courseCode(c.getCourseCode())
                .courseTitle(c.getTitle())
                .title(a.getTitle())
                .description(a.getDescription())
                .dueDate(a.getDueDate())
                .maxPoints(a.getMaxPoints())
                .submissionType(a.getSubmissionType())
                .createdAt(a.getCreatedAt())
                .build();
    }

    private AssignmentSummaryResponse toSummary(Assignment a) {
        return AssignmentSummaryResponse.builder()
                .id(a.getId())
                .courseId(a.getCourse().getId())
                .title(a.getTitle())
                .dueDate(a.getDueDate())
                .maxPoints(a.getMaxPoints())
                .submissionType(a.getSubmissionType())
                .build();
    }

    private SubmissionResponse toSubmissionResponse(AssignmentSubmission s) {
        Assignment a = s.getAssignment();
        Course c = a.getCourse();
        return SubmissionResponse.builder()
                .id(s.getId())
                .enrollmentId(s.getEnrollment().getId())
                .assignmentId(a.getId())
                .courseId(c.getId())
                .courseTitle(c.getTitle())
                .assignmentTitle(a.getTitle())
                .studentId(s.getEnrollment().getStudent().getStudentId())
                .contentText(s.getContentText())
                .fileUrl(s.getFileUrl())
                .submissionUrl(s.getSubmissionUrl())
                .submittedAt(s.getSubmittedAt())
                .build();
    }

    private SubmissionPageResponse toSubmissionPageResponse(Page<AssignmentSubmission> page) {
        List<SubmissionResponse> content = page.getContent().stream().map(this::toSubmissionResponse).toList();
        return new SubmissionPageResponse(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.isFirst(), page.isLast());
    }
}
