package com.scms.experience.notification.repository;

import com.scms.experience.notification.domain.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findAllByUser_Id(Long userId, Pageable pageable);

    Page<Notification> findAllByUser_IdAndReadAtIsNull(Long userId, Pageable pageable);

    Page<Notification> findAll(Pageable pageable);
}
