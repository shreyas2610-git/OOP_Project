package com.clubmanagement.repository;

import com.clubmanagement.model.Club;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class SupabaseClubRepositoryImpl extends BaseSupabaseRepository<Club, Long> implements ClubRepository {

    public SupabaseClubRepositoryImpl() {
        super(Club.class, Club[].class, "clubs");
    }

    @Override
    public Optional<Club> findByName(String name) {
        String url = getBaseUrl() + "?name=eq." + name;
        try {
            Club[] results = supabaseRestTemplate.getForObject(url, Club[].class);
            if (results != null && results.length > 0) {
                return Optional.of(results[0]);
            }
        } catch (Exception e) {
            // handle
        }
        return Optional.empty();
    }
}
