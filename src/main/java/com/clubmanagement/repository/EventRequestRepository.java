package com.clubmanagement.repository;

import com.clubmanagement.enums.EventStatus;
import com.clubmanagement.model.EventRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for EventRequest entity using Supabase.
 */
@Repository
public interface EventRequestRepository extends SupabaseRepository<EventRequest, Long> {

    List<EventRequest> findByStatus(EventStatus status);

    Optional<EventRequest> findByEventId(Long eventId);

    List<EventRequest> findByRequestedById(Long userId);
}
