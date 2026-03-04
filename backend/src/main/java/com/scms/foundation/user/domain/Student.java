package com.scms.foundation.user.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Foundation entity: students table. 1:1 with User; student_id = users.id.
 * Does not extend BaseEntity (different PK and no audit columns in table).
 */
@Entity
@Table(name = "students")
@Getter
@Setter
public class Student {

    @Id
    private Long studentId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "student_id", referencedColumnName = "id")
    private User user;

    @Column(name = "student_number", nullable = false, unique = true, length = 50)
    private String studentNumber;

    @Column(name = "enrollment_date", nullable = false)
    private LocalDate enrollmentDate;

    @Column(name = "expected_graduation")
    private LocalDate expectedGraduation;

    @Column(length = 100)
    private String major;

    @Column(length = 100)
    private String minor;

    @Column(precision = 3, scale = 2)
    private BigDecimal gpa = BigDecimal.ZERO;

    @Column(name = "total_credits_earned")
    private Integer totalCreditsEarned = 0;
}
