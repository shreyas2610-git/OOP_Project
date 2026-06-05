package com.clubmanagement.repository;

import com.clubmanagement.enums.EventStatus;
import com.clubmanagement.model.Event;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for Event entity hierarchy using Supabase.
 */
@Repository
public interface EventRepository extends SupabaseRepository<Event, Long> {

    List<Event> findByClubId(Long clubId);

    List<Event> findByStatus(EventStatus status);

    List<Event> findByDate(LocalDate date);

    List<Event> findByVenueId(Long venueId);

    List<Event> findByVenueIdAndDate(Long venueId, LocalDate date);

    List<Event> findByDateAndVenueId(LocalDate date, Long venueId);
}
