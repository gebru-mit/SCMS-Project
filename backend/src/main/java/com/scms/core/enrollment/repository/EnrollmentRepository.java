package com.scms.core.enrollment.repository;

import com.scms.core.enrollment.domain.Enrollment;
import com.scms.core.enrollment.domain.EnrollmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    Optional<Enrollment> findByStudent_StudentIdAndCourse_Id(Long studentId, Long courseId);

    boolean existsByStudent_StudentIdAndCourse_Id(Long studentId, Long courseId);

    boolean existsByStudent_StudentIdAndCourse_IdAndStatus(Long studentId, Long courseId, EnrollmentStatus status);

    Page<Enrollment> findAllByStudent_StudentId(Long studentId, Pageable pageable);

    Page<Enrollment> findAllByCourse_Id(Long courseId, Pageable pageable);

    Page<Enrollment> findAllByStatus(EnrollmentStatus status, Pageable pageable);

    Page<Enrollment> findAll(Pageable pageable);
}
