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

import java.time.LocalDate;

/**
 * Foundation entity: instructors table. 1:1 with User; instructor_id = users.id.
 * Does not extend BaseEntity (different PK and no audit columns in table).
 */
@Entity
@Table(name = "instructors")
@Getter
@Setter
public class Instructor {

    @Id
    private Long instructorId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "instructor_id", referencedColumnName = "id")
    private User user;

    @Column(length = 100)
    private String department;

    @Column(name = "office_location", length = 100)
    private String officeLocation;

    @Column(name = "office_hours", length = 100)
    private String officeHours;

    @Column(name = "hire_date")
    private LocalDate hireDate;
}
