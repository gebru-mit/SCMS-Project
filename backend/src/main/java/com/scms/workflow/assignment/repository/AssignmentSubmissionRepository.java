package com.scms.workflow.assignment.repository;

import com.scms.workflow.assignment.domain.AssignmentSubmission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssignmentSubmissionRepository extends JpaRepository<AssignmentSubmission, Long> {

    List<AssignmentSubmission> findByEnrollment_IdAndAssignment_Id(Long enrollmentId, Long assignmentId);

    Optional<AssignmentSubmission> findFirstByEnrollment_IdAndAssignment_IdOrderBySubmittedAtDesc(Long enrollmentId, Long assignmentId);

    Page<AssignmentSubmission> findAllByEnrollment_Id(Long enrollmentId, Pageable pageable);

    Page<AssignmentSubmission> findAllByAssignment_Id(Long assignmentId, Pageable pageable);

    Page<AssignmentSubmission> findAll(Pageable pageable);
}
