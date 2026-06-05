package com.clubmanagement.controller;

import com.clubmanagement.dto.response.ApiResponse;
import com.clubmanagement.dto.response.EventResponseDTO;
import com.clubmanagement.enums.EventStatus;
import com.clubmanagement.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Faculty Head operations.
 * Handles event approval/rejection at the faculty level.
 */
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class FacultyHeadController {

    private final EventService eventService;

    /**
     * POST /api/events/faculty-approve/{id} — Faculty approves an event.
     */
    @PostMapping("/faculty-approve/{id}")
    public ResponseEntity<ApiResponse<EventResponseDTO>> facultyApprove(
            @PathVariable Long id,
            @RequestParam Long facultyId,
            @RequestParam(required = false) String remarks) {

        EventResponseDTO approved = eventService.facultyApprove(id, facultyId, remarks);
        return ResponseEntity.ok(
                ApiResponse.success("Event approved by Faculty Head. Pending venue check.", approved));
    }

    /**
     * POST /api/events/faculty-reject/{id} — Faculty rejects an event.
     */
    @PostMapping("/faculty-reject/{id}")
    public ResponseEntity<ApiResponse<EventResponseDTO>> facultyReject(
            @PathVariable Long id,
            @RequestParam Long facultyId,
            @RequestParam(required = false) String remarks) {

        EventResponseDTO rejected = eventService.facultyReject(id, facultyId, remarks);
        return ResponseEntity.ok(
                ApiResponse.success("Event rejected by Faculty Head.", rejected));
    }

    /**
     * GET /api/events/pending-faculty — Get all events pending faculty approval.
     */
    @GetMapping("/pending-faculty")
    public ResponseEntity<ApiResponse<List<EventResponseDTO>>> getPendingFacultyApproval() {
        List<EventResponseDTO> events = eventService.getEventsByStatus(
                EventStatus.PENDING_FACULTY_APPROVAL);
        return ResponseEntity.ok(
                ApiResponse.success("Pending faculty approval events retrieved.", events));
    }
}
