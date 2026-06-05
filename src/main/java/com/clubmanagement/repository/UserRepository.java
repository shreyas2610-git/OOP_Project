package com.clubmanagement.repository;

import com.clubmanagement.model.User;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repository interface for User entity using Supabase.
 */
@Repository
public interface UserRepository extends SupabaseRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
