package com.scms.core.course.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * Academic Core entity: course_prerequisites table. Self-referencing many-to-many
 * between courses (course requires prerequisiteCourse). DB enforces course_id != prerequisite_course_id.
 */
@Entity
@Table(name = "course_prerequisites")
@IdClass(CoursePrerequisite.CoursePrerequisiteId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CoursePrerequisite {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prerequisite_course_id", nullable = false)
    private Course prerequisiteCourse;

    /**
     * Composite key for course_prerequisites (course_id, prerequisite_course_id).
     * Callers must ensure course != prerequisiteCourse (DB constraint chk_course_prereq_no_self).
     */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class CoursePrerequisiteId implements Serializable {
        private Long course;
        private Long prerequisiteCourse;
    }
}
