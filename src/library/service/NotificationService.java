package library.service;

import library.model.Notification;
import library.repository.NotificationRepository;

import java.util.List;

public class NotificationService {
    private NotificationRepository notificationRepository = new NotificationRepository();

    public List<Notification> getNotificationsByMemberId(int memberId) {
        if (memberId <= 0) {
            throw new IllegalArgumentException("Ogiltigt memberId.");
        }

        return notificationRepository.getNotificationsByMemberId(memberId);
    }

    public void markAllAsRead(int memberId) {
        if (memberId <= 0) {
            throw new IllegalArgumentException("Ogiltigt memberId.");
        }

        notificationRepository.markAllAsRead(memberId);
    }
}