package com.clubmanagement.repository;

import com.clubmanagement.enums.EventStatus;
import com.clubmanagement.model.Event;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Repository
public class SupabaseEventRepositoryImpl extends BaseSupabaseRepository<Event, Long> implements EventRepository {

    public SupabaseEventRepositoryImpl() {
        super(Event.class, Event[].class, "events");
    }

    @Override
    public List<Event> findByClubId(Long clubId) {
        String url = getBaseUrl() + "?club_id=eq." + clubId;
        try {
            Event[] results = supabaseRestTemplate.getForObject(url, Event[].class);
            if (results != null) {
                return Arrays.asList(results);
            }
        } catch (Exception e) {
            // handle
        }
        return List.of();
    }

    @Override
    public List<Event> findByStatus(EventStatus status) {
        String url = getBaseUrl() + "?status=eq." + status.name();
        try {
            Event[] results = supabaseRestTemplate.getForObject(url, Event[].class);
            if (results != null) {
                return Arrays.asList(results);
            }
        } catch (Exception e) {
            // handle
        }
        return List.of();
    }

    @Override
    public List<Event> findByDate(LocalDate date) {
        String url = getBaseUrl() + "?date=eq." + date.toString();
        try {
            Event[] results = supabaseRestTemplate.getForObject(url, Event[].class);
            if (results != null) {
                return Arrays.asList(results);
            }
        } catch (Exception e) {
            // handle
        }
        return List.of();
    }

    @Override
    public List<Event> findByVenueId(Long venueId) {
        String url = getBaseUrl() + "?venue_id=eq." + venueId;
        try {
            Event[] results = supabaseRestTemplate.getForObject(url, Event[].class);
            if (results != null) {
                return Arrays.asList(results);
            }
        } catch (Exception e) {
            // handle
        }
        return List.of();
    }

    @Override
    public List<Event> findByVenueIdAndDate(Long venueId, LocalDate date) {
        String url = getBaseUrl() + "?venue_id=eq." + venueId + "&date=eq." + date.toString();
        try {
            Event[] results = supabaseRestTemplate.getForObject(url, Event[].class);
            if (results != null) {
                return Arrays.asList(results);
            }
        } catch (Exception e) {
            // handle
        }
        return List.of();
    }

    @Override
    public List<Event> findByDateAndVenueId(LocalDate date, Long venueId) {
        return findByVenueIdAndDate(venueId, date);
    }
}
