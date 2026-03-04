package com.scms.foundation.auth.repository;

import com.scms.foundation.auth.domain.PasswordHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PasswordHistoryRepository extends JpaRepository<PasswordHistory, Long> {

    List<PasswordHistory> findByUser_IdOrderByCreatedAtDesc(Long userId, Pageable pageable);
}
