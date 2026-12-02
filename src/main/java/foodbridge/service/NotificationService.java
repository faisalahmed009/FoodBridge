package foodbridge.service;

import foodbridge.model.Notification;
import foodbridge.repository.FileStorage;
import foodbridge.util.DateUtils;
import foodbridge.util.IDGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service managing user notifications.
 * Allows sending targeted system messages upon critical state changes.
 */
public class NotificationService {
    private final FileStorage storage;
    private final List<Notification> notifications;

    public NotificationService(FileStorage storage) {
        this.storage = storage;
        this.notifications = storage.loadNotifications();
    }

    /**
     * Creates and stores a new notification for a specific user.
     */
    public synchronized void sendNotification(String userId, String title, String message) {
        Notification n = new Notification(
                IDGenerator.generate("NTF"),
                userId,
                title,
                message,
                DateUtils.now(),
                false
        );
        notifications.add(0, n);
        storage.saveNotifications(notifications);
    }

    /**
     * Retrieves all notifications for a specific user, newest first.
     */
    public synchronized List<Notification> getNotificationsForUser(String userId) {
        return notifications.stream()
                .filter(n -> n.getUserId().equalsIgnoreCase(userId))
                .collect(Collectors.toList());
    }

    /**
     * Counts unread notifications for a specific user.
     */
    public synchronized int getUnreadCount(String userId) {
        return (int) notifications.stream()
                .filter(n -> n.getUserId().equalsIgnoreCase(userId) && !n.isRead())
                .count();
    }

    /**
     * Marks all notifications for a user as read.
     */
    public synchronized void markAllAsRead(String userId) {
        boolean changed = false;
        for (Notification n : notifications) {
            if (n.getUserId().equalsIgnoreCase(userId) && !n.isRead()) {
                n.setRead(true);
                changed = true;
            }
        }
        if (changed) {
            storage.saveNotifications(notifications);
        }
    }

    /** Marks a single notification as read. */
    public synchronized void markAsRead(String notificationId) {
        for (Notification n : notifications) {
            if (n.getId().equalsIgnoreCase(notificationId) && !n.isRead()) {
                n.setRead(true);
                storage.saveNotifications(notifications);
                return;
            }
        }
    }
}
