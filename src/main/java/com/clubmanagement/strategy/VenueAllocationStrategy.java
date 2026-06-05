package com.clubmanagement.strategy;

import com.clubmanagement.model.Event;
import com.clubmanagement.model.Venue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Strategy Pattern interface for venue allocation.
 *
 * Different strategies determine how venues are suggested/allocated
 * for events. This demonstrates Runtime Polymorphism — the concrete
 * strategy is selected at runtime based on the caller's choice.
 *
 * @see com.clubmanagement.strategy.AutoSuggestStrategy
 * @see com.clubmanagement.strategy.ManualSelectionStrategy
 * @see com.clubmanagement.strategy.PriorityAllocationStrategy
 */
public interface VenueAllocationStrategy {

    /**
     * Allocate or suggest venues for the given event parameters.
     *
     * @param allVenues            all venues in the system
     * @param existingEvents       events already scheduled (for conflict detection)
     * @param requestedDate        the date the event is requested for
     * @param requestedStartTime   the requested start time
     * @param requestedEndTime     the requested end time
     * @param expectedParticipants the expected number of participants
     * @return a list of suitable/available venues
     */
    List<Venue> allocateVenue(
            List<Venue> allVenues,
            List<Event> existingEvents,
            LocalDate requestedDate,
            LocalTime requestedStartTime,
            LocalTime requestedEndTime,
            int expectedParticipants
    );
}
