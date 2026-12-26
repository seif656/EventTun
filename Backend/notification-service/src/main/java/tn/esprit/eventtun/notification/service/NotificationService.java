
package tn.esprit.eventtun.notification.service;

import tn.esprit.eventtun.notification.entity.Notification;
import tn.esprit.eventtun.notification.enums.NotificationChannel;
import tn.esprit.eventtun.notification.enums.NotificationStatus;
import tn.esprit.eventtun.notification.enums.NotificationType;
import tn.esprit.eventtun.notification.repository.NotificationRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    // Créer une notification In-App sans doublon
    public Notification createInAppNotification(
        Long userId,
        Long orderId,
        String title,
        String message) {

        boolean alreadyExists =
            notificationRepository.existsByUserIdAndOrderIdAndTypeAndChannel(
                userId,
                orderId,
                NotificationType.ORDER_CONFIRMED,
                NotificationChannel.IN_APP
            );

        if (alreadyExists) {
            System.out.println(
                "Notification already exists for order " + orderId
            );
            return null;
        }

        Notification notification = new Notification();

        notification.setUserId(userId);
        notification.setOrderId(orderId);
        notification.setType(NotificationType.ORDER_CONFIRMED);
        notification.setChannel(NotificationChannel.IN_APP);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setStatus(NotificationStatus.PENDING);

        try {
            return notificationRepository.saveAndFlush(notification);
        } catch (DataIntegrityViolationException e) {
            System.out.println(
                "Duplicate notification prevented for order " + orderId
            );
            return null;
        }
    }
}
