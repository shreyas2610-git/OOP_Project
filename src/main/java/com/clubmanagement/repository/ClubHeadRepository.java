package com.clubmanagement.repository;

import com.clubmanagement.model.ClubHead;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for ClubHead entity using Supabase.
 */
@Repository
public interface ClubHeadRepository extends SupabaseRepository<ClubHead, Long> {
}
