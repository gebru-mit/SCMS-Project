package com.scms.experience.review.repository;

import com.scms.experience.review.domain.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    Optional<Review> findByStudent_StudentIdAndCourse_Id(Long studentId, Long courseId);

    boolean existsByStudent_StudentIdAndCourse_Id(Long studentId, Long courseId);

    Page<Review> findAllByCourse_Id(Long courseId, Pageable pageable);

    Page<Review> findAllByStudent_StudentId(Long studentId, Pageable pageable);

    Page<Review> findAll(Pageable pageable);
}
