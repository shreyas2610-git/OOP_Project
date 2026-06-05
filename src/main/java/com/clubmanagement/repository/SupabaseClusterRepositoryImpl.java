package com.clubmanagement.repository;

import com.clubmanagement.model.Cluster;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;

@Repository
public class SupabaseClusterRepositoryImpl extends BaseSupabaseRepository<Cluster, Long> implements ClusterRepository {

    public SupabaseClusterRepositoryImpl() {
        super(Cluster.class, Cluster[].class, "clusters");
    }

    @Override
    public List<Cluster> findByClubId(Long clubId) {
        String url = getBaseUrl() + "?club_id=eq." + clubId;
        try {
            Cluster[] results = supabaseRestTemplate.getForObject(url, Cluster[].class);
            if (results != null) {
                return Arrays.asList(results);
            }
        } catch (Exception e) {
            // handle
        }
        return List.of();
    }
}
