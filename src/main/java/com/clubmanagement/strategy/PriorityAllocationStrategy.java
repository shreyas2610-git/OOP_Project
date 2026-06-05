package com.clubmanagement.strategy;

import com.clubmanagement.model.Event;
import com.clubmanagement.model.Venue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * STRATEGY PATTERN — Priority Allocation Strategy.
 *
 * Allocates venues based on a priority score that considers:
 * 1. Capacity fit (closer to expected participants = higher score)
 * 2. Amenities (projector, AC, whiteboard = bonus points)
 *
 * Returns venues sorted by priority score (highest first).
 *
 * Demonstrates: Strategy Pattern, Stream API, Lambda Expressions,
 *               Comparator with custom scoring.
 */
public class PriorityAllocationStrategy implements VenueAllocationStrategy {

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

        // Score and sort by priority (Lambda + Comparator)
        return allVenues.stream()
                .filter(venue -> !conflictingVenueIds.contains(venue.getId()))
                .filter(venue -> venue.getCapacity() != null && venue.getCapacity() >= expectedParticipants)
                .sorted(Comparator.comparingDouble(
                        (Venue venue) -> calculatePriorityScore(venue, expectedParticipants)
                ).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Calculates a priority score for a venue.
     * Higher score = better fit.
     *
     * Score formula:
     * - Base: 100 - |capacity - expected| (penalize over-capacity waste)
     * - Bonus: +10 for projector, +10 for AC, +5 for whiteboard
     */
    private double calculatePriorityScore(Venue venue, int expectedParticipants) {
        int cap = venue.getCapacity() != null ? venue.getCapacity() : 0;
        double score = 100.0 - Math.abs(cap - expectedParticipants);

        // Amenity bonuses
        if (Boolean.TRUE.equals(venue.getHasProjector())) score += 10;
        if (Boolean.TRUE.equals(venue.getHasAC()))        score += 10;
        if (Boolean.TRUE.equals(venue.getHasWhiteboard())) score += 5;

        return Math.max(score, 0); // Never negative
    }
}
