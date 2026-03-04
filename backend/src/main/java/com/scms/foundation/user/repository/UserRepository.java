package com.scms.foundation.user.repository;

import com.scms.foundation.user.domain.User;
import com.scms.foundation.user.domain.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Page<User> findAllByRole(UserRole role, Pageable pageable);

    Page<User> findAllByIsActive(Boolean isActive, Pageable pageable);

    Page<User> findAll(Pageable pageable);
}
