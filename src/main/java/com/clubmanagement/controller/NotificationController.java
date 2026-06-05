package com.clubmanagement.controller;

import com.clubmanagement.dto.response.ApiResponse;
import com.clubmanagement.dto.response.NotificationResponseDTO;
import com.clubmanagement.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for notification operations.
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * GET /api/notifications/user/{userId} — Get all notifications for a user.
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<NotificationResponseDTO>>> getUserNotifications(
            @PathVariable Long userId) {

        List<NotificationResponseDTO> notifications =
                notificationService.getNotificationsByUser(userId);
        return ResponseEntity.ok(
                ApiResponse.success("Notifications retrieved.", notifications));
    }

    /**
     * GET /api/notifications/user/{userId}/unread — Get unread notifications.
     */
    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<ApiResponse<List<NotificationResponseDTO>>> getUnreadNotifications(
            @PathVariable Long userId) {

        List<NotificationResponseDTO> notifications =
                notificationService.getUnreadNotifications(userId);
        return ResponseEntity.ok(
                ApiResponse.success("Unread notifications retrieved.", notifications));
    }

    /**
     * PUT /api/notifications/{id}/read — Mark a notification as read.
     */
    @PutMapping("/{id}/read")
    public ResponseEntity<ApiResponse<String>> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ResponseEntity.ok(
                ApiResponse.success("Notification marked as read.", null));
    }
}
