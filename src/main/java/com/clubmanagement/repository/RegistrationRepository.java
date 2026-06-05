package com.clubmanagement.repository;

import com.clubmanagement.model.Registration;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Registration entity using Supabase.
 */
@Repository
public interface RegistrationRepository extends SupabaseRepository<Registration, Long> {

    List<Registration> findByEventId(Long eventId);

    List<Registration> findByStudentId(Long studentId);

    Optional<Registration> findByStudentIdAndEventId(Long studentId, Long eventId);

    long countByEventId(Long eventId);
}
