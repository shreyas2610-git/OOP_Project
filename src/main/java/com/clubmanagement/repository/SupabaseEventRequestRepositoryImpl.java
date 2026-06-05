package com.clubmanagement.repository;

import com.clubmanagement.enums.EventStatus;
import com.clubmanagement.model.EventRequest;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Repository
public class SupabaseEventRequestRepositoryImpl extends BaseSupabaseRepository<EventRequest, Long> implements EventRequestRepository {

    public SupabaseEventRequestRepositoryImpl() {
        super(EventRequest.class, EventRequest[].class, "event_requests");
    }

    @Override
    public List<EventRequest> findByStatus(EventStatus status) {
        String url = getBaseUrl() + "?status=eq." + status.name();
        try {
            EventRequest[] results = supabaseRestTemplate.getForObject(url, EventRequest[].class);
            if (results != null) {
                return Arrays.asList(results);
            }
        } catch (Exception e) {
            // handle
        }
        return List.of();
    }

    @Override
    public Optional<EventRequest> findByEventId(Long eventId) {
        String url = getBaseUrl() + "?event_id=eq." + eventId;
        try {
            EventRequest[] results = supabaseRestTemplate.getForObject(url, EventRequest[].class);
            if (results != null && results.length > 0) {
                return Optional.of(results[0]);
            }
        } catch (Exception e) {
            // handle
        }
        return Optional.empty();
    }

    @Override
    public List<EventRequest> findByRequestedById(Long userId) {
        String url = getBaseUrl() + "?requested_by_id=eq." + userId;
        try {
            EventRequest[] results = supabaseRestTemplate.getForObject(url, EventRequest[].class);
            if (results != null) {
                return Arrays.asList(results);
            }
        } catch (Exception e) {
            // handle
        }
        return List.of();
    }
}
