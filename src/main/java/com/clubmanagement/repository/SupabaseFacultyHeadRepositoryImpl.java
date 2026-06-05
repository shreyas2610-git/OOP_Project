package com.clubmanagement.repository;

import com.clubmanagement.model.FacultyHead;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Repository
public class SupabaseFacultyHeadRepositoryImpl extends BaseSupabaseRepository<FacultyHead, Long> implements FacultyHeadRepository {

    public SupabaseFacultyHeadRepositoryImpl() {
        super(FacultyHead.class, FacultyHead[].class, "users");
    }

    @Override
    public List<FacultyHead> findAll() {
        String url = getBaseUrl() + "?user_type=eq.FACULTY_HEAD";
        try {
            FacultyHead[] results = supabaseRestTemplate.getForObject(url, FacultyHead[].class);
            if (results != null) {
                return Arrays.asList(results);
            }
        } catch (Exception e) {
            // handle
        }
        return List.of();
    }

    @Override
    public Optional<FacultyHead> findById(Long id) {
        String url = getBaseUrl() + "?id=eq." + id + "&user_type=eq.FACULTY_HEAD";
        try {
            FacultyHead[] results = supabaseRestTemplate.getForObject(url, FacultyHead[].class);
            if (results != null && results.length > 0) {
                return Optional.of(results[0]);
            }
        } catch (Exception e) {
            // handle
        }
        return Optional.empty();
    }
}
