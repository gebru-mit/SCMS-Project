package com.scms.workflow.grade.repository;

import com.scms.workflow.grade.domain.GradingCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GradingCategoryRepository extends JpaRepository<GradingCategory, Long> {

    List<GradingCategory> findByCourse_IdOrderByDisplayOrderAsc(Long courseId);
}
