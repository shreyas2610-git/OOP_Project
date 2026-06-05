package com.clubmanagement.controller;

import com.clubmanagement.dto.request.EventRequestDTO;
import com.clubmanagement.dto.response.ApiResponse;
import com.clubmanagement.dto.response.EventResponseDTO;
import com.clubmanagement.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Club Head operations.
 * Handles event creation and retrieval for the club lead.
 */
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class ClubHeadController {

    private final EventService eventService;

    /**
     * POST /api/events/create — Create a new event request.
     * Uses Factory Pattern internally to create the correct Event subclass.
     */
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<EventResponseDTO>> createEvent(
            @Valid @RequestBody EventRequestDTO dto) {

        EventResponseDTO created = eventService.createEvent(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Event created successfully. Pending Faculty approval.", created));
    }

    /**
     * GET /api/events/my-events?clubHeadId={id} — Get events created by a club head.
     */
    @GetMapping("/my-events")
    public ResponseEntity<ApiResponse<List<EventResponseDTO>>> getMyEvents(
            @RequestParam Long clubHeadId) {

        List<EventResponseDTO> events = eventService.getEventsByClubHead(clubHeadId);
        return ResponseEntity.ok(
                ApiResponse.success("Events retrieved successfully.", events));
    }

    /**
     * GET /api/events/{id} — Get event details by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EventResponseDTO>> getEvent(@PathVariable Long id) {
        EventResponseDTO event = eventService.getEventById(id);
        return ResponseEntity.ok(
                ApiResponse.success("Event retrieved successfully.", event));
    }

    /**
     * GET /api/events — Get all events sorted by date.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<EventResponseDTO>>> getAllEvents() {
        List<EventResponseDTO> events = eventService.getAllEventsSortedByDate();
        return ResponseEntity.ok(
                ApiResponse.success("All events retrieved.", events));
    }
}
