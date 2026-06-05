package com.clubmanagement.repository;

import com.clubmanagement.model.Club;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repository interface for Club entity using Supabase.
 */
@Repository
public interface ClubRepository extends SupabaseRepository<Club, Long> {

    Optional<Club> findByName(String name);
}
