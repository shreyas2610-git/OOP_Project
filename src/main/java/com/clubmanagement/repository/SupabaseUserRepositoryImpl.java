package com.clubmanagement.repository;

import com.clubmanagement.model.User;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class SupabaseUserRepositoryImpl extends BaseSupabaseRepository<User, Long> implements UserRepository {

    public SupabaseUserRepositoryImpl() {
        super(User.class, User[].class, "users");
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String url = getBaseUrl() + "?email=eq." + email;
        try {
            User[] results = supabaseRestTemplate.getForObject(url, User[].class);
            if (results != null && results.length > 0) {
                return Optional.of(results[0]);
            }
        } catch (Exception e) {
            // handle exception
        }
        return Optional.empty();
    }

    @Override
    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }
}
