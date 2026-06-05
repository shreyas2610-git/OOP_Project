package com.clubmanagement.service;

import com.clubmanagement.dto.request.EventRequestDTO;
import com.clubmanagement.dto.response.EventResponseDTO;
import com.clubmanagement.enums.EventStatus;
import com.clubmanagement.enums.EventType;
import com.clubmanagement.exception.*;
import com.clubmanagement.factory.EventFactory;
import com.clubmanagement.model.*;
import com.clubmanagement.repository.*;
import com.clubmanagement.util.Manageable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for Event operations.
 *
 * Demonstrates:
 * - Factory Pattern usage (EventFactory.createEvent)
 * - Manageable interface implementation
 * - Stream API and Lambda Expressions
 * - Collection Framework
 * - Exception Handling
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EventService implements Manageable<Event, Long> {

    private final EventRepository eventRepository;
    private final EventRequestRepository eventRequestRepository;
    private final ClubRepository clubRepository;
    private final UserRepository userRepository;
    private final VenueRepository venueRepository;
    private final RegistrationRepository registrationRepository;
    private final NotificationService notificationService;
    private final BudgetRepository budgetRepository;

    // ─── Factory Pattern: Create Event ─────────────────────────

    /**
     * Creates a new event using the Factory Pattern and persists it.
     * Also creates the associated EventRequest and Budget.
     *
     * @param dto the event creation request data
     * @return the created event as a response DTO
     */
    @Transactional
    public EventResponseDTO createEvent(EventRequestDTO dto) {
        log.info("Creating event: {} (type: {})", dto.getEventName(), dto.getEventType());

        // 1. Validate club exists
        Club club = clubRepository.findById(dto.getClubId())
                .orElseThrow(() -> new ClubNotFoundException(
                        "Club not found with ID: " + dto.getClubId()));

        // 2. Validate club head exists
        User clubHead = userRepository.findById(dto.getClubHeadId())
                .orElseThrow(() -> new UserNotFoundException(
                        "Club Head not found with ID: " + dto.getClubHeadId()));

        // 3. FACTORY PATTERN: Create the correct Event subclass
        Event event = EventFactory.createEvent(dto.getEventType());

        // 4. Set common fields
        event.setName(dto.getEventName());
        event.setDescription(dto.getDescription());
        event.setDate(dto.getDate());
        event.setStartTime(dto.getStartTime());
        event.setEndTime(dto.getEndTime());
        event.setEventType(dto.getEventType());
        event.setExpectedParticipants(dto.getExpectedParticipants());
        event.setChiefGuestRequired(dto.getChiefGuestRequired());
        event.setStatus(EventStatus.PENDING_FACULTY_APPROVAL);
        event.setClub(club);

        // 5. Set requested venue if provided
        if (dto.getRequestedVenueId() != null) {
            Venue venue = venueRepository.findById(dto.getRequestedVenueId())
                    .orElseThrow(() -> new VenueNotFoundException(
                            "Venue not found with ID: " + dto.getRequestedVenueId()));
            if (dto.getExpectedParticipants() != null && venue.getCapacity() != null && dto.getExpectedParticipants() > venue.getCapacity()) {
                throw new IllegalArgumentException("Expected participants (" + dto.getExpectedParticipants()
                        + ") exceeds the capacity of the requested venue '" + venue.getName() + "' (Capacity: " + venue.getCapacity() + ").");
            }
            event.setVenue(venue);
        }

        // 6. Create and associate Budget (HAS-A Composition)
        Budget budget = Budget.builder()
                .foodCost(dto.getFoodCost())
                .decorationCost(dto.getDecorationCost())
                .guestHonorarium(dto.getGuestHonorarium())
                .printingCost(dto.getPrintingCost())
                .miscellaneousCost(dto.getMiscellaneousCost())
                .approved(false)
                .build();
        budget.calculateTotalBudget();
        Budget savedBudget = budgetRepository.save(budget);
        event.setBudget(savedBudget);

        // 7. Set event-type-specific fields (Runtime Polymorphism)
        setEventSpecificFields(event, dto);

        // 8. Persist event
        Event savedEvent = eventRepository.save(event);

        // 9. Create EventRequest tracking record
        EventRequest eventRequest = EventRequest.builder()
                .event(savedEvent)
                .requestedBy(clubHead)
                .status(EventStatus.PENDING_FACULTY_APPROVAL)
                .remarks("Event created by " + clubHead.getName())
                .createdAt(LocalDateTime.now())
                .build();
        eventRequestRepository.save(eventRequest);

        // 10. Send notification to faculty head
        if (club.getFacultyHead() != null) {
            notificationService.sendNotification(
                    club.getFacultyHead().getId(),
                    "New event request: '" + savedEvent.getName()
                            + "' requires your approval.",
                    savedEvent.getId()
            );
        }

        log.info("Event created successfully: {} [ID: {}]", savedEvent.getName(), savedEvent.getId());
        return mapToResponseDTO(savedEvent);
    }

    // ─── Read Operations ───────────────────────────────────────

    /**
     * Get event by ID.
     */
    public EventResponseDTO getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException("Event not found with ID: " + id));
        return mapToResponseDTO(event);
    }

    /**
     * Get all events for a specific club.
     * Demonstrates Stream API + Lambda.
     */
    public List<EventResponseDTO> getEventsByClub(Long clubId) {
        return eventRepository.findByClubId(clubId)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get events created by a specific club head (via EventRequest).
     */
    public List<EventResponseDTO> getEventsByClubHead(Long clubHeadId) {
        return eventRequestRepository.findByRequestedById(clubHeadId)
                .stream()
                .map(EventRequest::getEvent)
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get all events with a specific status.
     */
    public List<EventResponseDTO> getEventsByStatus(EventStatus status) {
        return eventRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get all events sorted by date (Lambda + Comparator).
     */
    public List<EventResponseDTO> getAllEventsSortedByDate() {
        return eventRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Event::getDate)
                        .thenComparing(Event::getStartTime))
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // ─── Approval Operations ───────────────────────────────────

    /**
     * Faculty Head approves an event → status moves to PENDING_INFO_CELL.
     */
    @Transactional
    public EventResponseDTO facultyApprove(Long eventId, Long facultyId, String remarks) {
        Event event = findEventOrThrow(eventId);
        validateStatus(event, EventStatus.PENDING_FACULTY_APPROVAL);

        event.setStatus(EventStatus.PENDING_INFO_CELL);
        Event saved = eventRepository.save(event);

        // Update EventRequest
        EventRequest request = eventRequestRepository.findByEventId(eventId)
                .orElseThrow(() -> new EventNotFoundException("Event request not found for event: " + eventId));
        request.setStatus(EventStatus.PENDING_INFO_CELL);
        request.setFacultyRemarks(remarks != null ? remarks : "Approved by Faculty Head");
        request.setUpdatedAt(LocalDateTime.now());
        eventRequestRepository.save(request);

        // Notify Info Cell (using a generic notification)
        notificationService.sendNotification(
                null,
                "Event '" + saved.getName() + "' approved by Faculty. Venue check required.",
                saved.getId()
        );

        log.info("Faculty approved event: {} → PENDING_INFO_CELL", saved.getName());
        return mapToResponseDTO(saved);
    }

    /**
     * Faculty Head rejects an event.
     */
    @Transactional
    public EventResponseDTO facultyReject(Long eventId, Long facultyId, String remarks) {
        Event event = findEventOrThrow(eventId);
        validateStatus(event, EventStatus.PENDING_FACULTY_APPROVAL);

        event.setStatus(EventStatus.REJECTED);
        Event saved = eventRepository.save(event);

        EventRequest request = eventRequestRepository.findByEventId(eventId)
                .orElseThrow(() -> new EventNotFoundException("Event request not found for event: " + eventId));
        request.setStatus(EventStatus.REJECTED);
        request.setFacultyRemarks(remarks != null ? remarks : "Rejected by Faculty Head");
        request.setUpdatedAt(LocalDateTime.now());
        eventRequestRepository.save(request);

        log.info("Faculty rejected event: {}", saved.getName());
        return mapToResponseDTO(saved);
    }

    /**
     * Dean approves an event → status moves to APPROVED, budget released.
     */
    @Transactional
    public EventResponseDTO deanApprove(Long eventId, String remarks) {
        Event event = findEventOrThrow(eventId);
        validateStatus(event, EventStatus.PENDING_DEAN_APPROVAL);

        event.setStatus(EventStatus.APPROVED);

        // Release budget
        if (event.getBudget() != null && event.getBudget().getId() != null) {
            Budget budget = budgetRepository.findById(event.getBudget().getId())
                    .orElseThrow(() -> new EventNotFoundException("Budget not found with ID: " + event.getBudget().getId()));
            budget.setApproved(true);
            budgetRepository.save(budget);
            log.info("Budget of ₹{} released for event: {}",
                    budget.getTotalBudget(), event.getName());
        }

        Event saved = eventRepository.save(event);

        EventRequest request = eventRequestRepository.findByEventId(eventId)
                .orElseThrow(() -> new EventNotFoundException("Event request not found for event: " + eventId));
        request.setStatus(EventStatus.APPROVED);
        request.setDeanRemarks(remarks != null ? remarks : "Approved by Dean");
        request.setUpdatedAt(LocalDateTime.now());
        eventRequestRepository.save(request);

        // Notify club head
        notificationService.sendNotification(
                request.getRequestedBy().getId(),
                "🎉 Your event '" + saved.getName()
                        + "' has been APPROVED! Budget released. Event is now open for registrations.",
                saved.getId()
        );

        log.info("Dean approved event: {} → APPROVED", saved.getName());
        return mapToResponseDTO(saved);
    }

    /**
     * Dean rejects an event.
     */
    @Transactional
    public EventResponseDTO deanReject(Long eventId, String remarks) {
        Event event = findEventOrThrow(eventId);
        validateStatus(event, EventStatus.PENDING_DEAN_APPROVAL);

        event.setStatus(EventStatus.REJECTED);
        Event saved = eventRepository.save(event);

        EventRequest request = eventRequestRepository.findByEventId(eventId)
                .orElseThrow(() -> new EventNotFoundException("Event request not found for event: " + eventId));
        request.setStatus(EventStatus.REJECTED);
        request.setDeanRemarks(remarks != null ? remarks : "Rejected by Dean");
        request.setUpdatedAt(LocalDateTime.now());
        eventRequestRepository.save(request);

        log.info("Dean rejected event: {}", saved.getName());
        return mapToResponseDTO(saved);
    }

    // ─── Manageable Interface Implementation ───────────────────

    @Override
    public Event create(Event entity) {
        return eventRepository.save(entity);
    }

    @Override
    public Event update(Long id, Event entity) {
        findEventOrThrow(id);
        entity.setId(id);
        return eventRepository.save(entity);
    }

    @Override
    public void delete(Long id) {
        findEventOrThrow(id);
        eventRepository.deleteById(id);
    }

    // ─── Helper Methods ────────────────────────────────────────

    private Event findEventOrThrow(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException("Event not found with ID: " + id));
    }

    private void validateStatus(Event event, EventStatus expectedStatus) {
        if (event.getStatus() != expectedStatus) {
            throw new UnauthorizedActionException(
                    "Event is in status " + event.getStatus()
                            + ". Expected: " + expectedStatus);
        }
    }

    /**
     * Sets event-type-specific fields using instanceof checks.
     * Demonstrates Runtime Polymorphism.
     */
    private void setEventSpecificFields(Event event, EventRequestDTO dto) {
        if (event instanceof Workshop w) {
            w.setMaxTeamSize(dto.getMaxTeamSize());
            w.setToolsRequired(dto.getToolsRequired());
        } else if (event instanceof Seminar s) {
            s.setTopicArea(dto.getTopicArea());
            s.setSpeakerCount(dto.getSpeakerCount());
        } else if (event instanceof Competition c) {
            c.setPrizePool(dto.getPrizePool());
            c.setMaxTeams(dto.getMaxTeams());
            c.setRulesDocument(dto.getRulesDocument());
        } else if (event instanceof Hackathon h) {
            h.setDurationHours(dto.getDurationHours());
            h.setTechStack(dto.getTechStack());
            h.setMaxTeamSize(dto.getMaxTeamSize());
        } else if (event instanceof GuestLecture gl) {
            gl.setLecturerName(dto.getLecturerName());
            gl.setLecturerBio(dto.getLecturerBio());
        } else if (event instanceof CulturalEvent ce) {
            ce.setPerformanceType(dto.getPerformanceType());
            ce.setEquipmentNeeded(dto.getEquipmentNeeded());
        }
    }

    /**
     * Maps an Event entity to EventResponseDTO.
     * Demonstrates Lambda expression (method reference this::mapToResponseDTO).
     */
    public EventResponseDTO mapToResponseDTO(Event event) {
        long regCount = registrationRepository.countByEventId(event.getId());

        Budget budget = null;
        Double food = null;
        Double deco = null;
        Double guest = null;
        Double printing = null;
        Double misc = null;
        Double total = null;
        Boolean approved = null;
        Long bId = null;

        if (event.getBudget() != null && event.getBudget().getId() != null) {
            budget = budgetRepository.findById(event.getBudget().getId()).orElse(null);
            if (budget != null) {
                bId = budget.getId();
                food = budget.getFoodCost();
                deco = budget.getDecorationCost();
                guest = budget.getGuestHonorarium();
                printing = budget.getPrintingCost();
                total = budget.getTotalBudget();
                approved = budget.getApproved();
                
                double f = food != null ? food : 0.0;
                double d = deco != null ? deco : 0.0;
                double g = guest != null ? guest : 0.0;
                double p = printing != null ? printing : 0.0;
                double t = total != null ? total : 0.0;
                misc = t - (f + d + g + p);
            }
        }

        return EventResponseDTO.builder()
                .id(event.getId())
                .name(event.getName())
                .description(event.getDescription())
                .date(event.getDate())
                .startTime(event.getStartTime())
                .endTime(event.getEndTime())
                .status(event.getStatus())
                .eventType(event.getEventType())
                .expectedParticipants(event.getExpectedParticipants())
                .chiefGuestRequired(event.getChiefGuestRequired())
                .eventDetails(event.getEventDetails())
                .venueId(event.getVenue() != null ? event.getVenue().getId() : null)
                .venueName(event.getVenue() != null ? event.getVenue().getName() : null)
                .venueLocation(event.getVenue() != null ? event.getVenue().getLocation() : null)
                .venueCapacity(event.getVenue() != null ? event.getVenue().getCapacity() : null)
                .budgetId(bId)
                .totalBudget(total)
                .budgetApproved(approved)
                .foodCost(food)
                .decorationCost(deco)
                .guestHonorarium(guest)
                .printingCost(printing)
                .miscellaneousCost(misc)
                .clubId(event.getClub() != null ? event.getClub().getId() : null)
                .clubName(event.getClub() != null ? event.getClub().getName() : null)
                .registrationCount(regCount)
                .build();
    }
}
