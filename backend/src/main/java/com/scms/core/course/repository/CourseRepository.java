package com.scms.core.course.repository;

import com.scms.core.course.domain.Course;
import com.scms.core.course.domain.CourseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    Optional<Course> findByCourseCode(String courseCode);

    boolean existsByCourseCode(String courseCode);

    Page<Course> findAllByStatus(CourseStatus status, Pageable pageable);

    Page<Course> findAllByInstructor_InstructorId(Long instructorId, Pageable pageable);

    Page<Course> findAllByDepartment(String department, Pageable pageable);

    Page<Course> findAll(Pageable pageable);
}
