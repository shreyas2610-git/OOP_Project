package com.clubmanagement.strategy;

import com.clubmanagement.model.Event;
import com.clubmanagement.model.Venue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * STRATEGY PATTERN — AutoSuggest Strategy.
 *
 * Automatically finds the best-matching venues by:
 * 1. Filtering out venues with scheduling conflicts
 * 2. Filtering venues with capacity >= expected participants
 * 3. Returning the matching venues sorted by capacity (closest fit first)
 *
 * Demonstrates: Strategy Pattern, Stream API, Lambda Expressions.
 */
public class AutoSuggestStrategy implements VenueAllocationStrategy {

    @Override
    public List<Venue> allocateVenue(
            List<Venue> allVenues,
            List<Event> existingEvents,
            LocalDate requestedDate,
            LocalTime requestedStartTime,
            LocalTime requestedEndTime,
            int expectedParticipants) {

        // Step 1: Find venue IDs that have conflicts on the requested date/time
        // Conflict: (newStart < existingEnd) AND (newEnd > existingStart)
        List<Long> conflictingVenueIds = existingEvents.stream()
                .filter(event -> event.getVenue() != null)
                .filter(event -> event.getDate().equals(requestedDate))
                .filter(event -> requestedStartTime.isBefore(event.getEndTime())
                        && requestedEndTime.isAfter(event.getStartTime()))
                .map(event -> event.getVenue().getId())
                .distinct()
                .collect(Collectors.toList());

        // Step 2: Filter venues — no conflicts + sufficient capacity
        // Step 3: Sort by capacity (closest fit first) using Lambda
        return allVenues.stream()
                .filter(venue -> !conflictingVenueIds.contains(venue.getId()))
                .filter(venue -> venue.getCapacity() != null && venue.getCapacity() >= expectedParticipants)
                .sorted((v1, v2) -> {
                    int c1 = v1.getCapacity() != null ? v1.getCapacity() : 0;
                    int c2 = v2.getCapacity() != null ? v2.getCapacity() : 0;
                    return Integer.compare(c1, c2);
                })
                .collect(Collectors.toList());
    }
}
