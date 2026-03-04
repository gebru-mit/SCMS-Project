package com.scms.experience.notification.repository;

import com.scms.experience.notification.domain.NotificationPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationPreferenceRepository extends JpaRepository<NotificationPreference, Long> {

    List<NotificationPreference> findByUser_Id(Long userId);

    Optional<NotificationPreference> findByUser_IdAndChannelAndNotificationType(Long userId, com.scms.experience.notification.domain.NotificationChannel channel, String notificationType);
}
