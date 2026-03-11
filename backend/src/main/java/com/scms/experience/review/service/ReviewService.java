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
import com.scms.experience.review.dto.ReviewPageResponse;
import com.scms.experience.review.dto.ReviewResponse;
import com.scms.experience.review.dto.ReviewSummaryResponse;
import com.scms.experience.review.dto.ReviewUpdateRequest;
import com.scms.experience.review.repository.ReviewRepository;
import com.scms.foundation.user.domain.Student;
import com.scms.foundation.user.repository.StudentRepository;
import com.scms.foundation.user.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private static final int EDIT_WINDOW_DAYS = 7;

    private final ReviewRepository reviewRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            EnrollmentRepository enrollmentRepository,
            CourseRepository courseRepository,
            StudentRepository studentRepository) {
        this.reviewRepository = reviewRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional
    public ReviewResponse create(ReviewCreateRequest request) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        Student student = studentRepository.findById(userId)
                .orElseThrow(() -> new ForbiddenException("Only students can submit reviews"));

        Long courseId = request.getCourseId();
        if (!enrollmentRepository.existsByStudent_StudentIdAndCourse_IdAndStatus(
                student.getStudentId(), courseId, EnrollmentStatus.COMPLETED)) {
            throw new CourseNotCompletedException("You can only review a course you have completed");
        }
        if (reviewRepository.existsByStudent_StudentIdAndCourse_Id(student.getStudentId(), courseId)) {
            throw new DuplicateReviewException("You have already reviewed this course");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        Review review = new Review();
        review.setStudent(student);
        review.setCourse(course);
        review.setRating(request.getRating());
        review.setComment(request.getComment() != null ? request.getComment().trim() : null);
        review = reviewRepository.save(review);
        return toResponse(review);
    }

    @Transactional
    public ReviewResponse update(Long id, ReviewUpdateRequest request) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        if (!review.getStudent().getStudentId().equals(userId)) {
            throw new ForbiddenException("You can only edit your own review");
        }
        if (review.getCreatedAt().isBefore(LocalDateTime.now().minusDays(EDIT_WINDOW_DAYS))) {
            throw new ForbiddenException("Reviews can only be edited within 7 days of submission");
        }
        review.setRating(request.getRating());
        review.setComment(request.getComment() != null ? request.getComment().trim() : null);
        review = reviewRepository.save(review);
        return toResponse(review);
    }

    @Transactional(readOnly = true)
    public ReviewPageResponse listByCourse(Long courseId, Pageable pageable) {
        courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        Page<Review> page = reviewRepository.findAllByCourse_Id(courseId, pageable);
        return toPageResponse(page);
    }

    @Transactional(readOnly = true)
    public ReviewPageResponse listMyReviews(Pageable pageable) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        Student student = studentRepository.findById(userId)
                .orElseThrow(() -> new ForbiddenException("Only students have reviews"));
        Page<Review> page = reviewRepository.findAllByStudent_StudentId(student.getStudentId(), pageable);
        return toPageResponse(page);
    }

    @Transactional(readOnly = true)
    public ReviewResponse getById(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        return toResponse(review);
    }

    @Transactional(readOnly = true)
    public ReviewPageResponse listAll(Pageable pageable) {
        Page<Review> page = reviewRepository.findAll(pageable);
        return toPageResponse(page);
    }

    @Transactional(readOnly = true)
    public ReviewSummaryResponse getSummaryByCourse(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        List<Review> reviews = reviewRepository.findAllByCourse_Id(courseId, Pageable.unpaged()).getContent();
        if (reviews.isEmpty()) {
            return ReviewSummaryResponse.builder()
                    .courseId(course.getId())
                    .courseCode(course.getCourseCode())
                    .courseTitle(course.getTitle())
                    .averageRating(0.0)
                    .reviewCount(0L)
                    .build();
        }
        double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
        return ReviewSummaryResponse.builder()
                .courseId(course.getId())
                .courseCode(course.getCourseCode())
                .courseTitle(course.getTitle())
                .averageRating(Math.round(avg * 100.0) / 100.0)
                .reviewCount(reviews.size())
                .build();
    }

    @Transactional
    public void delete(Long id) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        boolean isOwner = review.getStudent().getStudentId().equals(userId);
        boolean isAdmin = isAdmin(userId);
        if (!isOwner && !isAdmin) {
            throw new ForbiddenException("You can only delete your own review, or an admin can delete any review");
        }
        reviewRepository.delete(review);
    }

    private boolean isAdmin(Long userId) {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getAuthorities() != null) {
            return auth.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        }
        return false;
    }

    private ReviewResponse toResponse(Review review) {
        return ReviewResponse.builder()
                .id(review.getId())
                .courseId(review.getCourse().getId())
                .courseCode(review.getCourse().getCourseCode())
                .courseTitle(review.getCourse().getTitle())
                .studentId(review.getStudent().getStudentId())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build();
    }

    private ReviewPageResponse toPageResponse(Page<Review> page) {
        List<ReviewResponse> content = page.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return new ReviewPageResponse(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
