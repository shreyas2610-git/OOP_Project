package com.clubmanagement.repository;

import com.clubmanagement.model.FacultyHead;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for FacultyHead entity using Supabase.
 */
@Repository
public interface FacultyHeadRepository extends SupabaseRepository<FacultyHead, Long> {
}
