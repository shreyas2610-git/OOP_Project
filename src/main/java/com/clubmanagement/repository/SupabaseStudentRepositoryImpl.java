package com.clubmanagement.repository;

import com.clubmanagement.model.Student;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Repository
public class SupabaseStudentRepositoryImpl extends BaseSupabaseRepository<Student, Long> implements StudentRepository {

    public SupabaseStudentRepositoryImpl() {
        super(Student.class, Student[].class, "users");
    }

    @Override
    public List<Student> findAll() {
        String url = getBaseUrl() + "?user_type=eq.STUDENT";
        try {
            Student[] results = supabaseRestTemplate.getForObject(url, Student[].class);
            if (results != null) {
                return Arrays.asList(results);
            }
        } catch (Exception e) {
            // handle
        }
        return List.of();
    }

    @Override
    public Optional<Student> findById(Long id) {
        String url = getBaseUrl() + "?id=eq." + id + "&user_type=eq.STUDENT";
        try {
            Student[] results = supabaseRestTemplate.getForObject(url, Student[].class);
            if (results != null && results.length > 0) {
                return Optional.of(results[0]);
            }
        } catch (Exception e) {
            // handle
        }
        return Optional.empty();
    }

    @Override
    public Optional<Student> findByEnrollmentNumber(String enrollmentNumber) {
        String url = getBaseUrl() + "?enrollmentNumber=eq." + enrollmentNumber + "&user_type=eq.STUDENT";
        try {
            Student[] results = supabaseRestTemplate.getForObject(url, Student[].class);
            if (results != null && results.length > 0) {
                return Optional.of(results[0]);
            }
        } catch (Exception e) {
            // handle
        }
        return Optional.empty();
    }
}
