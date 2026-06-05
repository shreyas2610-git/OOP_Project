package com.clubmanagement.singleton;

import com.clubmanagement.model.Notification;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * SINGLETON PATTERN: Ensures only one instance of NotificationManager
 * exists in the entire application.
 *
 * Responsibilities:
 * - Send notifications (logs to console as simulated email)
 * - Maintain an in-memory notification history
 * - Provide access to notification history
 *
 * Thread-safe via eager initialization (instance created at class loading).
 *
 * Demonstrates:
 * - Singleton Design Pattern
 * - Private constructor
 * - Static instance
 * - Collection Framework (List for history)
 *
 * NOTE: The actual DB persistence is handled by NotificationService.
 * This singleton manages the in-memory history and console logging.
 */
@Slf4j
public class NotificationManager {

    // ─── Singleton Instance (Eager Initialization) ─────────────
    private static final NotificationManager INSTANCE = new NotificationManager();

    // ─── In-memory notification history ────────────────────────
    private final List<Notification> notificationHistory;

    /**
     * Private constructor prevents external instantiation.
     */
    private NotificationManager() {
        this.notificationHistory = Collections.synchronizedList(new ArrayList<>());
        log.info("╔══════════════════════════════════════════════╗");
        log.info("║  NotificationManager Singleton Initialized  ║");
        log.info("╚══════════════════════════════════════════════╝");
    }

    /**
     * Returns the single instance of NotificationManager.
     *
     * @return the singleton instance
     */
    public static NotificationManager getInstance() {
        return INSTANCE;
    }

    /**
     * Sends a notification — logs to console (simulated email) and
     * adds to in-memory history.
     *
     * @param notification the notification to send
     */
    public void sendNotification(Notification notification) {
        // Simulate email sending via console log
        log.info("┌──────────────────────────────────────────────");
        log.info("│ 📧 NOTIFICATION SENT");
        log.info("│ To:      {} ({})",
                notification.getRecipient().getName(),
                notification.getRecipient().getEmail());
        log.info("│ Message: {}", notification.getMessage());
        if (notification.getEvent() != null) {
            log.info("│ Event:   {}", notification.getEvent().getName());
        }
        log.info("│ Time:    {}", notification.getSentAt());
        log.info("└──────────────────────────────────────────────");

        // Add to in-memory history
        notificationHistory.add(notification);
    }

    /**
     * Returns an unmodifiable view of the notification history.
     *
     * @return list of all notifications sent during this application session
     */
    public List<Notification> getNotifications() {
        return Collections.unmodifiableList(notificationHistory);
    }

    /**
     * Returns the count of notifications sent during this session.
     *
     * @return notification count
     */
    public int getNotificationCount() {
        return notificationHistory.size();
    }
}
