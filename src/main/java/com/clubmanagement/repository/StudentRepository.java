package com.clubmanagement.repository;

import com.clubmanagement.model.Student;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repository interface for Student entity using Supabase.
 */
@Repository
public interface StudentRepository extends SupabaseRepository<Student, Long> {

    Optional<Student> findByEnrollmentNumber(String enrollmentNumber);
}
