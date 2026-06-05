package com.clubmanagement.dto.response;

import lombok.*;

import java.time.LocalDateTime;

/**
 * Response DTO for notification data.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponseDTO {

    private Long id;
    private String message;
    private Long recipientId;
    private String recipientName;
    private Long eventId;
    private String eventName;
    private LocalDateTime sentAt;
    private Boolean isRead;
}
