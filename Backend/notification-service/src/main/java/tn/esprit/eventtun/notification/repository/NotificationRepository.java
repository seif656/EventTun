
package tn.esprit.eventtun.notification.repository;

import tn.esprit.eventtun.notification.entity.Notification;
import tn.esprit.eventtun.notification.enums.NotificationStatus;
import tn.esprit.eventtun.notification.enums.NotificationType;
import tn.esprit.eventtun.notification.enums.NotificationChannel;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository
    extends JpaRepository<Notification, Long> {

    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Notification> findByUserIdAndStatusOrderByCreatedAtDesc(
        Long userId,
        NotificationStatus status
    );

    long countByUserIdAndStatus(
        Long userId,
        NotificationStatus status
    );

    boolean existsByUserIdAndOrderIdAndTypeAndChannel(
        Long userId,
        Long orderId,
        NotificationType type,
        NotificationChannel channel
    );
}
