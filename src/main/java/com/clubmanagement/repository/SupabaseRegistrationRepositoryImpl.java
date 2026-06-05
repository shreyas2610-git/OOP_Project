package com.clubmanagement.repository;

import com.clubmanagement.model.Registration;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Repository
public class SupabaseRegistrationRepositoryImpl extends BaseSupabaseRepository<Registration, Long> implements RegistrationRepository {

    public SupabaseRegistrationRepositoryImpl() {
        super(Registration.class, Registration[].class, "registrations");
    }

    @Override
    public List<Registration> findByEventId(Long eventId) {
        String url = getBaseUrl() + "?event_id=eq." + eventId;
        try {
            Registration[] results = supabaseRestTemplate.getForObject(url, Registration[].class);
            if (results != null) {
                return Arrays.asList(results);
            }
        } catch (Exception e) {
            // handle
        }
        return List.of();
    }

    @Override
    public List<Registration> findByStudentId(Long studentId) {
        String url = getBaseUrl() + "?student_id=eq." + studentId;
        try {
            Registration[] results = supabaseRestTemplate.getForObject(url, Registration[].class);
            if (results != null) {
                return Arrays.asList(results);
            }
        } catch (Exception e) {
            // handle
        }
        return List.of();
    }

    @Override
    public Optional<Registration> findByStudentIdAndEventId(Long studentId, Long eventId) {
        String url = getBaseUrl() + "?student_id=eq." + studentId + "&event_id=eq." + eventId;
        try {
            Registration[] results = supabaseRestTemplate.getForObject(url, Registration[].class);
            if (results != null && results.length > 0) {
                return Optional.of(results[0]);
            }
        } catch (Exception e) {
            // handle
        }
        return Optional.empty();
    }

    @Override
    public long countByEventId(Long eventId) {
        return findByEventId(eventId).size();
    }
}
