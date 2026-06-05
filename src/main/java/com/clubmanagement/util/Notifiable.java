package com.clubmanagement.util;

/**
 * Interface for entities/services that can send notifications.
 * Demonstrates the Interface concept in OOP.
 */
public interface Notifiable {

    /**
     * Send a notification with the given message to the specified recipient.
     *
     * @param recipientId the user ID of the notification recipient
     * @param message     the notification message
     * @param eventId     the related event ID (nullable)
     */
    void sendNotification(Long recipientId, String message, Long eventId);
}
