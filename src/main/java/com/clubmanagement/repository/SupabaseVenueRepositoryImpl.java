package com.clubmanagement.repository;

import com.clubmanagement.model.Venue;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class SupabaseVenueRepositoryImpl extends BaseSupabaseRepository<Venue, Long> implements VenueRepository {

    public SupabaseVenueRepositoryImpl() {
        super(Venue.class, Venue[].class, "venues");
    }

    @Override
    public Optional<Venue> findByName(String name) {
        String url = getBaseUrl() + "?name=eq." + name;
        try {
            Venue[] results = supabaseRestTemplate.getForObject(url, Venue[].class);
            if (results != null && results.length > 0) {
                return Optional.of(results[0]);
            }
        } catch (Exception e) {
            // handle exception
        }
        return Optional.empty();
    }
}
