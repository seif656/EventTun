
package tn.esprit.eventtun.notification.controller;

import tn.esprit.eventtun.notification.entity.Notification;
import tn.esprit.eventtun.notification.repository.NotificationRepository;
import tn.esprit.eventtun.notification.enums.NotificationStatus;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    private final NotificationRepository notificationRepository;

    public NotificationController(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    // 1. Récupérer toutes les notifications d'un utilisateur
    @GetMapping("/user/{userId}")
    public List<Notification> getNotificationsByUser(
        @PathVariable Long userId) {

        return notificationRepository
            .findByUserIdOrderByCreatedAtDesc(userId);
    }

    // 2. Récupérer les notifications selon leur statut
    @GetMapping("/user/{userId}/status/{status}")
    public List<Notification> getNotificationsByStatus(
        @PathVariable Long userId,
        @PathVariable NotificationStatus status) {

        return notificationRepository
            .findByUserIdAndStatusOrderByCreatedAtDesc(
                userId, status);
    }

    // 3. Compter les notifications selon leur statut
    @GetMapping("/user/{userId}/count/{status}")
    public long countNotifications(
        @PathVariable Long userId,
        @PathVariable NotificationStatus status) {

        return notificationRepository
            .countByUserIdAndStatus(userId, status);
    }

    // 4. Marquer une notification comme lue
    @PutMapping("/{notificationId}/read")
    public Notification markAsRead(
        @PathVariable Long notificationId) {

        Notification notification = notificationRepository
            .findById(notificationId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Notification introuvable"
            ));

        notification.setStatus(NotificationStatus.READ);
        notification.setReadAt(LocalDateTime.now());

        return notificationRepository.save(notification);
    }

    // 5. Supprimer une notification
    @DeleteMapping("/{notificationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNotification(
        @PathVariable Long notificationId) {

        Notification notification = notificationRepository
            .findById(notificationId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Notification introuvable"
            ));

        notificationRepository.delete(notification);
    }
}
