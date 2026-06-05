package com.clubmanagement.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * DTO for student registration to an event.
 * Sent via POST /api/registrations/register.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistrationRequestDTO {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Event ID is required")
    private Long eventId;
}
