package com.clubmanagement.service;

import com.clubmanagement.dto.response.NotificationResponseDTO;
import com.clubmanagement.exception.UserNotFoundException;
import com.clubmanagement.model.Event;
import com.clubmanagement.model.Notification;
import com.clubmanagement.model.User;
import com.clubmanagement.repository.EventRepository;
import com.clubmanagement.repository.NotificationRepository;
import com.clubmanagement.repository.UserRepository;
import com.clubmanagement.singleton.NotificationManager;
import com.clubmanagement.util.Notifiable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for Notification operations.
 *
 * Implements the {@link Notifiable} interface and uses the
 * {@link NotificationManager} Singleton for console logging.
 *
 * Demonstrates:
 * - Singleton Pattern usage (NotificationManager.getInstance())
 * - Notifiable interface implementation
 * - Stream API and Lambda Expressions
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService implements Notifiable {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    /**
     * Sends a notification to a user, persists it in DB,
     * and logs it via the Singleton NotificationManager.
     */
    @Override
    public void sendNotification(Long recipientId, String message, Long eventId) {
        // If recipientId is null, log a generic notification
        if (recipientId == null) {
            log.info("📢 System notification: {} (Event ID: {})", message, eventId);
            return;
        }

        User recipient = userRepository.findById(recipientId)
                .orElseThrow(() -> new UserNotFoundException(
                        "Recipient not found with ID: " + recipientId));

        Event event = null;
        if (eventId != null) {
            event = eventRepository.findById(eventId).orElse(null);
        }

        // Build notification entity
        Notification notification = Notification.builder()
                .message(message)
                .recipient(recipient)
                .event(event)
                .sentAt(LocalDateTime.now())
                .isRead(false)
                .build();

        // Persist to database
        Notification saved = notificationRepository.save(notification);

        // SINGLETON PATTERN: Use NotificationManager for console logging
        NotificationManager.getInstance().sendNotification(saved);
    }

    /**
     * Get all notifications for a user, sorted by most recent first.
     * Demonstrates Stream API + Lambda.
     */
    public List<NotificationResponseDTO> getNotificationsByUser(Long userId) {
        return notificationRepository.findByRecipientIdOrderBySentAtDesc(userId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get unread notifications for a user.
     */
    public List<NotificationResponseDTO> getUnreadNotifications(Long userId) {
        return notificationRepository.findByRecipientIdAndIsReadFalse(userId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Mark a notification as read.
     */
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Notification not found with ID: " + notificationId));
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    private NotificationResponseDTO mapToDTO(Notification n) {
        return NotificationResponseDTO.builder()
                .id(n.getId())
                .message(n.getMessage())
                .recipientId(n.getRecipient().getId())
                .recipientName(n.getRecipient().getName())
                .eventId(n.getEvent() != null ? n.getEvent().getId() : null)
                .eventName(n.getEvent() != null ? n.getEvent().getName() : null)
                .sentAt(n.getSentAt())
                .isRead(n.getIsRead())
                .build();
    }
}
