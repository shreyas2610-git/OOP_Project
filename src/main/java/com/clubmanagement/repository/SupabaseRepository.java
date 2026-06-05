package com.clubmanagement.repository;

import java.util.List;
import java.util.Optional;

/**
 * Generic repository interface to mimic JpaRepository operations using Supabase REST API.
 */
public interface SupabaseRepository<T, ID> {
    Optional<T> findById(ID id);
    List<T> findAll();
    T save(T entity);
    void deleteById(ID id);
    long count();
    void deleteAll();
}
