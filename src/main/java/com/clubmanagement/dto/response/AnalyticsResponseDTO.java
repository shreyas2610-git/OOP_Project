package com.clubmanagement.dto.response;

import com.clubmanagement.enums.EventType;
import lombok.*;

import java.util.Map;

/**
 * Response DTO for analytics data.
 * Contains event statistics, participant counts, and breakdowns.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsResponseDTO {

    private Long totalEvents;
    private Long totalRegistrations;
    private Long approvedEvents;
    private Long pendingEvents;
    private Map<EventType, Long> eventTypeBreakdown;
    private Double averageParticipants;
    private Double totalBudgetReleased;
    private String mostPopularEvent;
    private String mostActiveClub;
    private Map<String, Long> venueUtilization;
    private Double registrationRate;
}
