package com.scms.foundation.user.repository;

import com.scms.foundation.user.domain.Instructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InstructorRepository extends JpaRepository<Instructor, Long> {

    Page<Instructor> findAllByDepartment(String department, Pageable pageable);

    Page<Instructor> findAll(Pageable pageable);
}
