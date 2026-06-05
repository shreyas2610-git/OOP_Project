package com.clubmanagement.repository;

import com.clubmanagement.model.ClubHead;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Repository
public class SupabaseClubHeadRepositoryImpl extends BaseSupabaseRepository<ClubHead, Long> implements ClubHeadRepository {

    public SupabaseClubHeadRepositoryImpl() {
        super(ClubHead.class, ClubHead[].class, "users");
    }

    @Override
    public List<ClubHead> findAll() {
        String url = getBaseUrl() + "?user_type=eq.CLUB_HEAD";
        try {
            ClubHead[] results = supabaseRestTemplate.getForObject(url, ClubHead[].class);
            if (results != null) {
                return Arrays.asList(results);
            }
        } catch (Exception e) {
            // handle
        }
        return List.of();
    }

    @Override
    public Optional<ClubHead> findById(Long id) {
        String url = getBaseUrl() + "?id=eq." + id + "&user_type=eq.CLUB_HEAD";
        try {
            ClubHead[] results = supabaseRestTemplate.getForObject(url, ClubHead[].class);
            if (results != null && results.length > 0) {
                return Optional.of(results[0]);
            }
        } catch (Exception e) {
            // handle
        }
        return Optional.empty();
    }
}
