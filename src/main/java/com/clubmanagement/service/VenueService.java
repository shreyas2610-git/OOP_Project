package com.clubmanagement.service;

import com.clubmanagement.dto.response.VenueResponseDTO;
import com.clubmanagement.enums.EventStatus;
import com.clubmanagement.exception.*;
import com.clubmanagement.model.Event;
import com.clubmanagement.model.EventRequest;
import com.clubmanagement.model.Venue;
import com.clubmanagement.repository.EventRepository;
import com.clubmanagement.repository.EventRequestRepository;
import com.clubmanagement.repository.VenueRepository;
import com.clubmanagement.strategy.AutoSuggestStrategy;
import com.clubmanagement.strategy.ManualSelectionStrategy;
import com.clubmanagement.strategy.PriorityAllocationStrategy;
import com.clubmanagement.strategy.VenueAllocationStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for Venue operations including conflict detection
 * and strategy-based venue allocation.
 *
 * Demonstrates:
 * - Strategy Pattern (VenueAllocationStrategy)
 * - Runtime Polymorphism (strategy selected at runtime)
 * - Stream API and Lambda Expressions
 * - Custom Exception Handling (VenueConflictException)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VenueService {

    private final VenueRepository venueRepository;
    private final EventRepository eventRepository;
    private final EventRequestRepository eventRequestRepository;
    private final NotificationService notificationService;

    // ─── Venue Conflict Detection ──────────────────────────────

    /**
     * Checks if a venue has a scheduling conflict for the given date/time.
     *
     * Conflict condition: (newStart < existingEnd) AND (newEnd > existingStart)
     *
     * @throws VenueConflictException if a conflict is detected
     */
    public boolean checkVenueConflict(Long venueId, LocalDate date,
                                       LocalTime startTime, LocalTime endTime) {
        List<Event> existingEvents = eventRepository.findByVenueIdAndDate(venueId, date);

        // Stream API + Lambda: detect overlapping events
        boolean hasConflict = existingEvents.stream()
                .filter(e -> e.getStatus() != EventStatus.REJECTED)
                .anyMatch(e ->
                        startTime.isBefore(e.getEndTime())
                                && endTime.isAfter(e.getStartTime())
                );

        if (hasConflict) {
            throw new VenueConflictException(
                    "Venue (ID: " + venueId + ") is already booked on " + date
                            + " between overlapping times. Please choose a different venue or time.");
        }

        return false; // No conflict
    }

    // ─── Strategy Pattern: Venue Allocation ────────────────────

    /**
     * Finds suitable venues using the specified strategy.
     * Demonstrates Runtime Polymorphism — the strategy is selected at runtime.
     *
     * @param eventId      the event to allocate a venue for
     * @param strategyType "AUTO", "MANUAL", or "PRIORITY"
     * @return list of suitable venues
     */
    public List<VenueResponseDTO> findAvailableVenues(Long eventId, String strategyType) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException("Event not found with ID: " + eventId));

        // Runtime Polymorphism: select strategy at runtime
        VenueAllocationStrategy strategy = switch (strategyType.toUpperCase()) {
            case "AUTO"     -> new AutoSuggestStrategy();
            case "MANUAL"   -> new ManualSelectionStrategy();
            case "PRIORITY" -> new PriorityAllocationStrategy();
            default -> throw new IllegalArgumentException(
                    "Unknown strategy: " + strategyType + ". Use AUTO, MANUAL, or PRIORITY.");
        };

        log.info("Using {} strategy for venue allocation (Event: {})",
                strategyType, event.getName());

        List<Venue> allVenues = venueRepository.findAll();
        List<Event> otherEvents = eventRepository.findAll().stream()
                .filter(e -> !e.getId().equals(eventId))
                .collect(Collectors.toList());

        // Delegate to the strategy (Runtime Polymorphism)
        List<Venue> suitableVenues = strategy.allocateVenue(
                allVenues, otherEvents,
                event.getDate(), event.getStartTime(), event.getEndTime(),
                event.getExpectedParticipants() != null ? event.getExpectedParticipants() : 0
        );

        // Map to DTOs using Stream API + Lambda
        return suitableVenues.stream()
                .map(venue -> VenueResponseDTO.builder()
                        .id(venue.getId())
                        .name(venue.getName())
                        .location(venue.getLocation())
                        .capacity(venue.getCapacity())
                        .hasProjector(venue.getHasProjector())
                        .hasAC(venue.getHasAC())
                        .hasWhiteboard(venue.getHasWhiteboard())
                        .available(true)
                        .build())
                .collect(Collectors.toList());
    }

    // ─── Venue Approval / Rejection (Info Cell) ────────────────

    /**
     * Info Cell approves the venue for an event.
     */
    @Transactional
    public void approveVenue(Long eventId, Long venueId, String remarks) {
        try {
            Event event = eventRepository.findById(eventId)
                    .orElseThrow(() -> new EventNotFoundException("Event not found with ID: " + eventId));

            if (event.getStatus() != EventStatus.PENDING_INFO_CELL) {
                throw new UnauthorizedActionException(
                        "Event is not pending Info Cell review. Current status: " + event.getStatus());
            }

            // Determine the target venue to approve/validate
            Long targetVenueId = (venueId != null) ? venueId : (event.getVenue() != null ? event.getVenue().getId() : null);
            if (targetVenueId == null) {
                throw new IllegalArgumentException("No venue specified or associated with this event.");
            }

            // Check for conflicts on this venue (excluding the current event itself)
            List<Event> existingEvents = eventRepository.findByVenueIdAndDate(targetVenueId, event.getDate());
            boolean hasConflict = existingEvents.stream()
                    .filter(e -> !e.getId().equals(eventId))
                    .filter(e -> e.getStatus() != EventStatus.REJECTED && e.getStatus() != EventStatus.VENUE_REJECTED)
                    .anyMatch(e ->
                            event.getStartTime().isBefore(e.getEndTime())
                                    && event.getEndTime().isAfter(e.getStartTime())
                    );

            EventRequest request = eventRequestRepository.findByEventId(eventId)
                    .orElseThrow(() -> new EventNotFoundException("Event request not found"));

            if (hasConflict) {
                // Automatically reject since venue has a scheduling conflict
                event.setStatus(EventStatus.VENUE_REJECTED);
                eventRepository.save(event);

                request.setStatus(EventStatus.VENUE_REJECTED);
                request.setVenueRemarks(remarks != null ? remarks : "Venue allocation rejected due to slot conflict.");
                request.setUpdatedAt(java.time.LocalDateTime.now());
                eventRequestRepository.save(request);

                // Find all alternative available venues for this date/time slot
                List<VenueResponseDTO> availableVenues = getAvailableVenues(event.getDate(), event.getStartTime(), event.getEndTime());
                String availableVenuesStr = availableVenues.stream()
                        .map(v -> v.getName() + " (ID: " + v.getId() + ")")
                        .collect(Collectors.joining(", "));

                String message = "Venue conflict detected for '" + event.getName() + "'. Allocation rejected. " +
                        (availableVenuesStr.isEmpty() ? "No other venues available." : "Available options: " + availableVenuesStr);

                notificationService.sendNotification(
                        request.getRequestedBy().getId(),
                        message,
                        event.getId()
                );

                log.info("Venue conflict detected for event: {} (Venue ID: {}) → VENUE_REJECTED", event.getName(), targetVenueId);
                return;
            }

            Venue finalVenue = venueRepository.findById(targetVenueId)
                    .orElseThrow(() -> new VenueNotFoundException("Venue not found with ID: " + targetVenueId));

            if (event.getExpectedParticipants() != null && finalVenue.getCapacity() != null && event.getExpectedParticipants() > finalVenue.getCapacity()) {
                throw new IllegalArgumentException("Expected participants (" + event.getExpectedParticipants()
                        + ") exceeds the capacity of the assigned venue '" + finalVenue.getName() + "' (Capacity: " + finalVenue.getCapacity() + ").");
            }

            event.setVenue(finalVenue);

            event.setStatus(EventStatus.PENDING_DEAN_APPROVAL);
            eventRepository.save(event);

            // Update EventRequest
            request.setStatus(EventStatus.PENDING_DEAN_APPROVAL);
            request.setVenueRemarks(remarks != null ? remarks : "Venue approved by Info Cell");
            request.setUpdatedAt(java.time.LocalDateTime.now());
            eventRequestRepository.save(request);

            // Notify
            notificationService.sendNotification(
                    request.getRequestedBy().getId(),
                    "Venue approved for '" + event.getName() + "'. Pending Dean approval.",
                    event.getId()
            );

            log.info("Venue approved for event: {} → PENDING_DEAN_APPROVAL", event.getName());
        } catch (Exception e) {
            log.error("Exception in approveVenue", e);
            throw e;
        }
    }

    /**
     * Info Cell rejects the venue for an event.
     */
    @Transactional
    public void rejectVenue(Long eventId, String remarks) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException("Event not found with ID: " + eventId));

        if (event.getStatus() != EventStatus.PENDING_INFO_CELL) {
            throw new UnauthorizedActionException(
                    "Event is not pending Info Cell review. Current status: " + event.getStatus());
        }

        event.setStatus(EventStatus.VENUE_REJECTED);
        eventRepository.save(event);

        EventRequest request = eventRequestRepository.findByEventId(eventId)
                .orElseThrow(() -> new EventNotFoundException("Event request not found"));
        request.setStatus(EventStatus.VENUE_REJECTED);
        request.setVenueRemarks(remarks != null ? remarks : "Venue rejected by Info Cell");
        request.setUpdatedAt(java.time.LocalDateTime.now());
        eventRequestRepository.save(request);

        log.info("Venue rejected for event: {} → VENUE_REJECTED", event.getName());
    }

    // ─── Read Operations ───────────────────────────────────────

    /**
     * Get all venues.
     */
    public List<VenueResponseDTO> getAllVenues() {
        return venueRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get available venues for a specific date/time slot.
     */
    public List<VenueResponseDTO> getAvailableVenues(LocalDate date,
                                                      LocalTime startTime,
                                                      LocalTime endTime) {
        List<Venue> allVenues = venueRepository.findAll();
        List<Event> eventsOnDate = eventRepository.findByDate(date);

        // Stream API: filter out venues with conflicts
        List<Long> conflictingIds = eventsOnDate.stream()
                .filter(e -> e.getVenue() != null)
                .filter(e -> e.getStatus() != EventStatus.REJECTED)
                .filter(e -> startTime.isBefore(e.getEndTime())
                        && endTime.isAfter(e.getStartTime()))
                .map(e -> e.getVenue().getId())
                .distinct()
                .collect(Collectors.toList());

        return allVenues.stream()
                .filter(v -> !conflictingIds.contains(v.getId()))
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public VenueResponseDTO createVenue(VenueResponseDTO dto) {
        if (dto.getCapacity() == null || dto.getCapacity() <= 0) {
            throw new IllegalArgumentException("Capacity is required and must be at least 1.");
        }
        if (venueRepository.findByName(dto.getName()).isPresent()) {
            throw new IllegalArgumentException("Venue with name '" + dto.getName() + "' already exists.");
        }
        Venue venue = Venue.builder()
                .name(dto.getName())
                .location(dto.getLocation())
                .capacity(dto.getCapacity())
                .hasProjector(dto.getHasProjector() != null ? dto.getHasProjector() : false)
                .hasAC(dto.getHasAC() != null ? dto.getHasAC() : false)
                .hasWhiteboard(dto.getHasWhiteboard() != null ? dto.getHasWhiteboard() : false)
                .build();
        Venue saved = venueRepository.save(venue);
        log.info("Created venue: {}", saved.getName());
        return mapToDTO(saved);
    }

    private VenueResponseDTO mapToDTO(Venue venue) {
        return VenueResponseDTO.builder()
                .id(venue.getId())
                .name(venue.getName())
                .location(venue.getLocation())
                .capacity(venue.getCapacity())
                .hasProjector(venue.getHasProjector())
                .hasAC(venue.getHasAC())
                .hasWhiteboard(venue.getHasWhiteboard())
                .build();
    }
}
