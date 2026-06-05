package com.clubmanagement.dto.request;

import com.clubmanagement.enums.EventType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO for creating a new event request.
 * Sent by ClubHead via POST /api/events/create.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventRequestDTO {

    @NotBlank(message = "Event name is required")
    private String eventName;

    private String description;

    @NotNull(message = "Event date is required")
    private LocalDate date;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    private LocalTime endTime;

    @NotNull(message = "Event type is required")
    private EventType eventType;

    private Long requestedVenueId;

    private Integer expectedParticipants;

    private Boolean chiefGuestRequired;

    @NotNull(message = "Club ID is required")
    private Long clubId;

    @NotNull(message = "Club Head ID is required")
    private Long clubHeadId;

    // ─── Budget Fields ─────────────────────────────────────────

    private Double foodCost;
    private Double decorationCost;
    private Double guestHonorarium;
    private Double printingCost;
    private Double miscellaneousCost;

    // ─── Event-Type-Specific Fields ────────────────────────────

    // Workshop
    private Integer maxTeamSize;
    private String toolsRequired;

    // Seminar
    private String topicArea;
    private Integer speakerCount;

    // Competition
    private Double prizePool;
    private Integer maxTeams;
    private String rulesDocument;

    // Hackathon
    private Integer durationHours;
    private String techStack;

    // Guest Lecture
    private String lecturerName;
    private String lecturerBio;

    // Cultural
    private String performanceType;
    private String equipmentNeeded;
}
