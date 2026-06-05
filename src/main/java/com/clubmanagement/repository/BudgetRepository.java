package com.clubmanagement.repository;

import com.clubmanagement.model.Budget;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Budget entity using Supabase.
 */
@Repository
public interface BudgetRepository extends SupabaseRepository<Budget, Long> {
}
