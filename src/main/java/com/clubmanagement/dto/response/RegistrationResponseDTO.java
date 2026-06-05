package com.clubmanagement.dto.response;

import lombok.*;

import java.time.LocalDateTime;

/**
 * Response DTO for registration data.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistrationResponseDTO {

    private Long id;
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private String enrollmentNumber;
    private Long eventId;
    private String eventName;
    private LocalDateTime registeredAt;
}
