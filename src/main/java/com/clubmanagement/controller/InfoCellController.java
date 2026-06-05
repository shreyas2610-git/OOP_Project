package com.clubmanagement.controller;

import com.clubmanagement.dto.request.VenueDecisionDTO;
import com.clubmanagement.dto.response.ApiResponse;
import com.clubmanagement.dto.response.VenueResponseDTO;
import com.clubmanagement.service.VenueService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * REST Controller for Info Cell operations.
 * Handles venue availability checks, approval, and rejection.
 * Uses Strategy Pattern for venue allocation.
 */
@RestController
@RequestMapping("/api/venues")
@RequiredArgsConstructor
public class InfoCellController {

    private final VenueService venueService;

    /**
     * POST /api/venues/check/{eventId} — Check venue availability using a strategy.
     *
     * Strategy options: AUTO, MANUAL, PRIORITY
     * Demonstrates Runtime Polymorphism via Strategy Pattern.
     */
    @PostMapping("/check/{eventId}")
    public ResponseEntity<ApiResponse<List<VenueResponseDTO>>> checkVenueAvailability(
            @PathVariable Long eventId,
            @RequestParam(defaultValue = "AUTO") String strategy) {

        List<VenueResponseDTO> venues = venueService.findAvailableVenues(eventId, strategy);
        return ResponseEntity.ok(
                ApiResponse.success("Available venues found using " + strategy + " strategy.", venues));
    }

    /**
     * POST /api/venues/approve/{eventId} — Approve venue for an event.
     */
    @PostMapping("/approve/{eventId}")
    public ResponseEntity<ApiResponse<String>> approveVenue(
            @PathVariable Long eventId,
            @RequestBody(required = false) VenueDecisionDTO decision) {

        Long venueId = decision != null ? decision.getVenueId() : null;
        String remarks = decision != null ? decision.getRemarks() : null;

        venueService.approveVenue(eventId, venueId, remarks);
        return ResponseEntity.ok(
                ApiResponse.success("Venue approved for event. Pending Dean approval.", null));
    }

    /**
     * POST /api/venues/reject/{eventId} — Reject venue for an event.
     */
    @PostMapping("/reject/{eventId}")
    public ResponseEntity<ApiResponse<String>> rejectVenue(
            @PathVariable Long eventId,
            @RequestBody(required = false) VenueDecisionDTO decision) {

        String remarks = decision != null ? decision.getRemarks() : null;
        venueService.rejectVenue(eventId, remarks);
        return ResponseEntity.ok(
                ApiResponse.success("Venue allocation rejected.", null));
    }

    /**
     * GET /api/venues — Retrieve all venues.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<VenueResponseDTO>>> getAllVenues() {
        List<VenueResponseDTO> venues = venueService.getAllVenues();
        return ResponseEntity.ok(
                ApiResponse.success("All venues retrieved.", venues));
    }

    /**
     * GET /api/venues/available — Get available venues for a date/time slot.
     */
    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<VenueResponseDTO>>> getAvailableVenues(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime end) {

        List<VenueResponseDTO> venues = venueService.getAvailableVenues(date, start, end);
        return ResponseEntity.ok(
                ApiResponse.success("Available venues for the requested time slot.", venues));
    }

    /**
     * POST /api/venues — Create a new venue.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<VenueResponseDTO>> createVenue(
            @RequestBody VenueResponseDTO dto) {
        VenueResponseDTO created = venueService.createVenue(dto);
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED)
                .body(ApiResponse.success("Venue created successfully.", created));
    }
}
