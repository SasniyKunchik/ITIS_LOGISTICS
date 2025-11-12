package ru.itis.service;

import ru.itis.entity.Notification;
import ru.itis.repository.NotificationRepository;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void markNotificationsAsRead(List<Notification> notifications) throws SQLException {
        for (Notification notification : notifications) {
            if (!notification.isRead()) {
                markAsRead(notification.getId());
            }
        }
    }

    public Notification createNotification(Long userId, String message) throws SQLException {
        Notification notification = Notification.builder()
                .userId(userId)
                .message(message)
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build();

        return notificationRepository.save(notification);
    }

    public List<Notification> getNotificationsForUser(Long userId) throws SQLException {
        return notificationRepository.findByUserId(userId);
    }

    public void markAsRead(Long notificationId) throws SQLException {

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NoSuchElementException("Уведомление с ID " + notificationId + " не найдено"));

        notification.setRead(true);
        notificationRepository.update(notification);
    }

    public long countUnreadNotificationsForUser(Long userId) throws SQLException {
        List<Notification> allUserNotifications = notificationRepository.findByUserId(userId);

        return allUserNotifications.stream()
                .filter(notification -> !notification.isRead())
                .count();
    }

    public void deleteNotification(Long notificationId) throws SQLException {
        notificationRepository.delete(notificationId);
    }
}