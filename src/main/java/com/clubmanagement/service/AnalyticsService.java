package com.clubmanagement.service;

import com.clubmanagement.dto.response.AnalyticsResponseDTO;
import com.clubmanagement.dto.response.EventResponseDTO;
import com.clubmanagement.enums.EventStatus;
import com.clubmanagement.enums.EventType;
import com.clubmanagement.model.Club;
import com.clubmanagement.model.Event;
import com.clubmanagement.model.Registration;
import com.clubmanagement.model.Venue;
import com.clubmanagement.repository.ClubRepository;
import com.clubmanagement.repository.EventRepository;
import com.clubmanagement.repository.RegistrationRepository;
import com.clubmanagement.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service layer for analytics and reporting.
 *
 * HEAVILY demonstrates:
 * - Stream API (filter, map, count, sorted, collect, groupingBy)
 * - Lambda Expressions (Comparator, Predicate, Function)
 * - Collection Framework (List, Map)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final ClubRepository clubRepository;
    private final VenueRepository venueRepository;
    private final EventService eventService;

    // ─── Participant Analytics (Stream API) ────────────────────

    /**
     * Total participants registered for a specific event.
     * Demonstrates Stream API count().
     */
    public long totalParticipants(Long eventId) {
        return registrationRepository.findByEventId(eventId)
                .stream()
                .count();
    }

    /**
     * Total registrations across all events.
     */
    public long totalRegistrations() {
        return registrationRepository.findAll()
                .stream()
                .count();
    }

    // ─── Event Calendar Sorting (Stream + Lambda) ──────────────

    /**
     * Returns all events sorted by the specified field.
     * Demonstrates Lambda Expressions with Comparator.
     *
     * @param sortBy "date", "name", "type", or "status"
     */
    public List<EventResponseDTO> getEventCalendar(String sortBy) {
        List<Event> events = eventRepository.findAll();

        // Lambda + Comparator: sort by different fields
        Comparator<Event> comparator = switch (sortBy.toLowerCase()) {
            case "name"   -> Comparator.comparing(Event::getName, String.CASE_INSENSITIVE_ORDER);
            case "type"   -> Comparator.comparing(event -> event.getEventType().name());
            case "status" -> Comparator.comparing(event -> event.getStatus().name());
            default       -> Comparator.comparing(Event::getDate)
                                    .thenComparing(Event::getStartTime);
        };

        // Stream API: sorted + map + collect
        return events.stream()
                .sorted(comparator)
                .map(eventService::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // ─── Club Summary Analytics ────────────────────────────────

    /**
     * Generates an analytics summary for a specific club.
     * Demonstrates Stream API: filter, count, groupingBy, average.
     */
    public AnalyticsResponseDTO getClubSummary(Long clubId) {
        List<Event> clubEvents = eventRepository.findByClubId(clubId);
        List<Registration> allRegistrations = registrationRepository.findAll();

        // Stream API: count events by status
        long totalEvents = clubEvents.stream().count();

        long approvedEvents = clubEvents.stream()
                .filter(e -> e.getStatus() == EventStatus.APPROVED
                        || e.getStatus() == EventStatus.COMPLETED)
                .count();

        long pendingEvents = clubEvents.stream()
                .filter(e -> e.getStatus() == EventStatus.PENDING_FACULTY_APPROVAL
                        || e.getStatus() == EventStatus.PENDING_INFO_CELL
                        || e.getStatus() == EventStatus.PENDING_DEAN_APPROVAL)
                .count();

        // Stream API: count registrations for this club's events
        // Lambda: filter registrations belonging to club events
        List<Long> clubEventIds = clubEvents.stream()
                .map(Event::getId)
                .collect(Collectors.toList());

        long totalRegistrations = allRegistrations.stream()
                .filter(r -> clubEventIds.contains(r.getEvent().getId()))
                .count();

        // Stream API: groupingBy event type (Collectors.groupingBy + counting)
        Map<EventType, Long> eventTypeBreakdown = clubEvents.stream()
                .collect(Collectors.groupingBy(
                        Event::getEventType,
                        Collectors.counting()
                ));

        // Stream API: average participants
        double avgParticipants = clubEvents.stream()
                .filter(e -> e.getExpectedParticipants() != null)
                .mapToInt(Event::getExpectedParticipants)
                .average()
                .orElse(0.0);

        // Pre-fetch collections to map IDs to Names and avoid NPE due to lazy/skeleton JPA objects
        Map<Long, String> clubEventIdToNameMap = clubEvents.stream()
                .collect(Collectors.toMap(Event::getId, Event::getName));

        Map<Long, String> venueIdToNameMap = venueRepository.findAll().stream()
                .collect(Collectors.toMap(Venue::getId, Venue::getName));

        // Advanced Stream: total budget released
        double totalBudgetReleased = clubEvents.stream()
                .filter(e -> (e.getStatus() == EventStatus.APPROVED || e.getStatus() == EventStatus.COMPLETED) && e.getBudget() != null)
                .mapToDouble(e -> e.getBudget().getTotalBudget() != null ? e.getBudget().getTotalBudget() : 0.0)
                .sum();

        // Advanced Stream: most popular event in this club (NPE safe mapping via pre-fetched map)
        String mostPopularEvent = allRegistrations.stream()
                .filter(r -> r.getEvent() != null && clubEventIds.contains(r.getEvent().getId()))
                .map(r -> clubEventIdToNameMap.getOrDefault(r.getEvent().getId(), "Unknown Event"))
                .collect(Collectors.groupingBy(name -> name, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("None");

        // Club name
        String clubName = clubEvents.isEmpty() ? "None" : clubEvents.get(0).getClub().getName();

        // Advanced Stream: venue utilization (NPE safe mapping)
        Map<String, Long> venueUtilization = clubEvents.stream()
                .filter(e -> (e.getStatus() == EventStatus.APPROVED || e.getStatus() == EventStatus.COMPLETED) && e.getVenue() != null)
                .map(e -> venueIdToNameMap.getOrDefault(e.getVenue().getId(), "Unknown Venue"))
                .collect(Collectors.groupingBy(name -> name, Collectors.counting()));

        // Advanced Stream: registration rate compared to expected participants
        long expectedSum = clubEvents.stream()
                .filter(e -> (e.getStatus() == EventStatus.APPROVED || e.getStatus() == EventStatus.COMPLETED) && e.getExpectedParticipants() != null)
                .mapToInt(Event::getExpectedParticipants)
                .sum();
        double registrationRate = expectedSum > 0 ? ((double) totalRegistrations / expectedSum) * 100.0 : 0.0;

        return AnalyticsResponseDTO.builder()
                .totalEvents(totalEvents)
                .totalRegistrations(totalRegistrations)
                .approvedEvents(approvedEvents)
                .pendingEvents(pendingEvents)
                .eventTypeBreakdown(eventTypeBreakdown)
                .averageParticipants(avgParticipants)
                .totalBudgetReleased(totalBudgetReleased)
                .mostPopularEvent(mostPopularEvent)
                .mostActiveClub(clubName)
                .venueUtilization(venueUtilization)
                .registrationRate(registrationRate)
                .build();
    }

    /**
     * Get a global analytics summary across all clubs.
     */
    public AnalyticsResponseDTO getGlobalSummary() {
        List<Event> allEvents = eventRepository.findAll();
        List<Registration> allRegistrations = registrationRepository.findAll();

        long totalEvents = allEvents.stream().count();

        long approvedEvents = allEvents.stream()
                .filter(e -> e.getStatus() == EventStatus.APPROVED
                        || e.getStatus() == EventStatus.COMPLETED)
                .count();

        long pendingEvents = allEvents.stream()
                .filter(e -> e.getStatus() != EventStatus.APPROVED
                        && e.getStatus() != EventStatus.REJECTED
                        && e.getStatus() != EventStatus.COMPLETED)
                .count();

        Map<EventType, Long> breakdown = allEvents.stream()
                .collect(Collectors.groupingBy(
                        Event::getEventType,
                        Collectors.counting()
                ));

        double avgParticipants = allEvents.stream()
                .filter(e -> e.getExpectedParticipants() != null)
                .mapToInt(Event::getExpectedParticipants)
                .average()
                .orElse(0.0);

        // Pre-fetch mappings for IDs to avoid skeleton/lazy NPEs
        Map<Long, String> eventIdToNameMap = allEvents.stream()
                .collect(Collectors.toMap(Event::getId, Event::getName));

        Map<Long, String> clubIdToNameMap = clubRepository.findAll().stream()
                .collect(Collectors.toMap(Club::getId, Club::getName));

        Map<Long, String> venueIdToNameMap = venueRepository.findAll().stream()
                .collect(Collectors.toMap(Venue::getId, Venue::getName));

        // Advanced Stream: total budget released
        double totalBudgetReleased = allEvents.stream()
                .filter(e -> (e.getStatus() == EventStatus.APPROVED || e.getStatus() == EventStatus.COMPLETED) && e.getBudget() != null)
                .mapToDouble(e -> e.getBudget().getTotalBudget() != null ? e.getBudget().getTotalBudget() : 0.0)
                .sum();

        // Advanced Stream: most popular event overall (NPE safe)
        String mostPopularEvent = allRegistrations.stream()
                .filter(r -> r.getEvent() != null)
                .map(r -> eventIdToNameMap.getOrDefault(r.getEvent().getId(), "Unknown Event"))
                .collect(Collectors.groupingBy(name -> name, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("None");

        // Advanced Stream: most active club overall (NPE safe)
        String mostActiveClub = allEvents.stream()
                .filter(e -> (e.getStatus() == EventStatus.APPROVED || e.getStatus() == EventStatus.COMPLETED) && e.getClub() != null)
                .map(e -> clubIdToNameMap.getOrDefault(e.getClub().getId(), "Unknown Club"))
                .collect(Collectors.groupingBy(name -> name, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("None");

        // Advanced Stream: venue utilization overall (NPE safe)
        Map<String, Long> venueUtilization = allEvents.stream()
                .filter(e -> (e.getStatus() == EventStatus.APPROVED || e.getStatus() == EventStatus.COMPLETED) && e.getVenue() != null)
                .map(e -> venueIdToNameMap.getOrDefault(e.getVenue().getId(), "Unknown Venue"))
                .collect(Collectors.groupingBy(name -> name, Collectors.counting()));

        // Advanced Stream: registration rate compared to expected participants
        long expectedSum = allEvents.stream()
                .filter(e -> (e.getStatus() == EventStatus.APPROVED || e.getStatus() == EventStatus.COMPLETED) && e.getExpectedParticipants() != null)
                .mapToInt(Event::getExpectedParticipants)
                .sum();
        double registrationRate = expectedSum > 0 ? ((double) allRegistrations.size() / expectedSum) * 100.0 : 0.0;

        return AnalyticsResponseDTO.builder()
                .totalEvents(totalEvents)
                .totalRegistrations((long) allRegistrations.size())
                .approvedEvents(approvedEvents)
                .pendingEvents(pendingEvents)
                .eventTypeBreakdown(breakdown)
                .averageParticipants(avgParticipants)
                .totalBudgetReleased(totalBudgetReleased)
                .mostPopularEvent(mostPopularEvent)
                .mostActiveClub(mostActiveClub)
                .venueUtilization(venueUtilization)
                .registrationRate(registrationRate)
                .build();
    }
}
