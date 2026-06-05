package com.clubmanagement.dto.response;

import com.clubmanagement.enums.EventStatus;
import com.clubmanagement.enums.EventType;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Response DTO for event data returned to clients.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventResponseDTO {

    private Long id;
    private String name;
    private String description;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private EventStatus status;
    private EventType eventType;
    private Integer expectedParticipants;
    private Boolean chiefGuestRequired;
    private String eventDetails;

    // Venue info
    private Long venueId;
    private String venueName;
    private String venueLocation;
    private Integer venueCapacity;

    // Budget info
    private Long budgetId;
    private Double totalBudget;
    private Boolean budgetApproved;
    private Double foodCost;
    private Double decorationCost;
    private Double guestHonorarium;
    private Double printingCost;
    private Double miscellaneousCost;

    // Club info
    private Long clubId;
    private String clubName;

    // Registration count
    private Long registrationCount;
}
