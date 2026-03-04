package com.scms.workflow.grade.repository;

import com.scms.workflow.grade.domain.Grade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {

    Optional<Grade> findByEnrollment_IdAndAssignment_Id(Long enrollmentId, Long assignmentId);

    Page<Grade> findAllByEnrollment_Id(Long enrollmentId, Pageable pageable);

    Page<Grade> findAllByAssignment_Id(Long assignmentId, Pageable pageable);

    Page<Grade> findAll(Pageable pageable);
}
