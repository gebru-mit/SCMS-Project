package com.scms.core.course.repository;

import com.scms.core.course.domain.CoursePrerequisite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoursePrerequisiteRepository extends JpaRepository<CoursePrerequisite, CoursePrerequisite.CoursePrerequisiteId> {

    List<CoursePrerequisite> findByCourse_Id(Long courseId);

    List<CoursePrerequisite> findByPrerequisiteCourse_Id(Long prerequisiteCourseId);

    boolean existsByCourse_IdAndPrerequisiteCourse_Id(Long courseId, Long prerequisiteCourseId);
}
