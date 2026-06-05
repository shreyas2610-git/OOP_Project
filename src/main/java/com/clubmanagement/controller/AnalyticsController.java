package com.clubmanagement.controller;

import com.clubmanagement.dto.response.AnalyticsResponseDTO;
import com.clubmanagement.dto.response.ApiResponse;
import com.clubmanagement.dto.response.EventResponseDTO;
import com.clubmanagement.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for analytics and reporting.
 * Uses Stream API and Lambda extensively in the service layer.
 */
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    /**
     * GET /api/analytics/event/{eventId}/participants — Get participant count.
     */
    @GetMapping("/event/{eventId}/participants")
    public ResponseEntity<ApiResponse<Long>> getParticipantCount(
            @PathVariable Long eventId) {

        long count = analyticsService.totalParticipants(eventId);
        return ResponseEntity.ok(
                ApiResponse.success("Participant count retrieved.", count));
    }

    /**
     * GET /api/analytics/events/calendar — Get sorted event calendar.
     * @param sortBy "date" (default), "name", "type", or "status"
     */
    @GetMapping("/events/calendar")
    public ResponseEntity<ApiResponse<List<EventResponseDTO>>> getEventCalendar(
            @RequestParam(defaultValue = "date") String sortBy) {

        List<EventResponseDTO> events = analyticsService.getEventCalendar(sortBy);
        return ResponseEntity.ok(
                ApiResponse.success("Event calendar sorted by " + sortBy + ".", events));
    }

    /**
     * GET /api/analytics/club/{clubId}/summary — Get club analytics summary.
     */
    @GetMapping("/club/{clubId}/summary")
    public ResponseEntity<ApiResponse<AnalyticsResponseDTO>> getClubSummary(
            @PathVariable Long clubId) {

        AnalyticsResponseDTO summary = analyticsService.getClubSummary(clubId);
        return ResponseEntity.ok(
                ApiResponse.success("Club analytics summary.", summary));
    }

    /**
     * GET /api/analytics/summary — Get global analytics summary.
     */
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<AnalyticsResponseDTO>> getGlobalSummary() {
        AnalyticsResponseDTO summary = analyticsService.getGlobalSummary();
        return ResponseEntity.ok(
                ApiResponse.success("Global analytics summary.", summary));
    }
}
