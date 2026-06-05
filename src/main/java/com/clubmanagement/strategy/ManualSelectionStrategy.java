package com.clubmanagement.strategy;

import com.clubmanagement.model.Event;
import com.clubmanagement.model.Venue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * STRATEGY PATTERN — Manual Selection Strategy.
 *
 * Returns ALL available venues (no conflicts on the requested date/time)
 * without filtering by capacity. This allows the faculty to manually
 * choose from the full list of available options.
 *
 * Demonstrates: Strategy Pattern, Stream API, Lambda Expressions.
 */
public class ManualSelectionStrategy implements VenueAllocationStrategy {

    @Override
    public List<Venue> allocateVenue(
            List<Venue> allVenues,
            List<Event> existingEvents,
            LocalDate requestedDate,
            LocalTime requestedStartTime,
            LocalTime requestedEndTime,
            int expectedParticipants) {

        // Find conflicting venue IDs
        List<Long> conflictingVenueIds = existingEvents.stream()
                .filter(event -> event.getVenue() != null)
                .filter(event -> event.getDate().equals(requestedDate))
                .filter(event -> requestedStartTime.isBefore(event.getEndTime())
                        && requestedEndTime.isAfter(event.getStartTime()))
                .map(event -> event.getVenue().getId())
                .distinct()
                .collect(Collectors.toList());

        // Return ALL venues that are not conflicting (no capacity filter)
        return allVenues.stream()
                .filter(venue -> !conflictingVenueIds.contains(venue.getId()))
                .collect(Collectors.toList());
    }
}
