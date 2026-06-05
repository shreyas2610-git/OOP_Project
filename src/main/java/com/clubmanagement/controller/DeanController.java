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
 * REST Controller for Dean Student Welfare operations.
 * Handles final event approval/rejection and budget release.
 */
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class DeanController {

    private final EventService eventService;

    /**
     * POST /api/events/dean-approve/{id} — Dean approves event + releases budget.
     */
    @PostMapping("/dean-approve/{id}")
    public ResponseEntity<ApiResponse<EventResponseDTO>> deanApprove(
            @PathVariable Long id,
            @RequestParam(required = false) String remarks) {

        EventResponseDTO approved = eventService.deanApprove(id, remarks);
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Event APPROVED by Dean. Budget released. Open for registrations.",
                        approved));
    }

    /**
     * POST /api/events/dean-reject/{id} — Dean rejects event.
     */
    @PostMapping("/dean-reject/{id}")
    public ResponseEntity<ApiResponse<EventResponseDTO>> deanReject(
            @PathVariable Long id,
            @RequestParam(required = false) String remarks) {

        EventResponseDTO rejected = eventService.deanReject(id, remarks);
        return ResponseEntity.ok(
                ApiResponse.success("Event rejected by Dean.", rejected));
    }

    /**
     * GET /api/events/pending-dean — Get all events pending Dean approval.
     */
    @GetMapping("/pending-dean")
    public ResponseEntity<ApiResponse<List<EventResponseDTO>>> getPendingDeanApproval() {
        List<EventResponseDTO> events = eventService.getEventsByStatus(
                EventStatus.PENDING_DEAN_APPROVAL);
        return ResponseEntity.ok(
                ApiResponse.success("Events pending Dean approval.", events));
    }
}
