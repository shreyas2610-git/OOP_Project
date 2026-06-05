package com.clubmanagement.repository;

import com.clubmanagement.model.Venue;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repository interface for Venue entity using Supabase.
 */
@Repository
public interface VenueRepository extends SupabaseRepository<Venue, Long> {

    Optional<Venue> findByName(String name);
}
