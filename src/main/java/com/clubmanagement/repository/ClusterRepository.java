package com.clubmanagement.repository;

import com.clubmanagement.model.Cluster;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Cluster entity using Supabase.
 */
@Repository
public interface ClusterRepository extends SupabaseRepository<Cluster, Long> {

    List<Cluster> findByClubId(Long clubId);
}
