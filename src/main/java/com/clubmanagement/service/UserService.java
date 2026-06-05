package com.clubmanagement.service;

import com.clubmanagement.enums.Role;
import com.clubmanagement.exception.ClubNotFoundException;
import com.clubmanagement.exception.UserNotFoundException;
import com.clubmanagement.model.*;
import com.clubmanagement.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final FacultyHeadRepository facultyHeadRepository;
    private final ClubHeadRepository clubHeadRepository;
    private final ClubRepository clubRepository;

    @Transactional
    public Student createStudent(Student student) {
        if (userRepository.existsByEmail(student.getEmail())) {
            throw new IllegalArgumentException("User with email '" + student.getEmail() + "' already exists.");
        }
        student.setRole(Role.STUDENT);
        log.info("Creating student: {}", student.getName());
        return studentRepository.save(student);
    }

    @Transactional
    public FacultyHead createFacultyHead(FacultyHead facultyHead) {
        if (userRepository.existsByEmail(facultyHead.getEmail())) {
            throw new IllegalArgumentException("User with email '" + facultyHead.getEmail() + "' already exists.");
        }
        facultyHead.setRole(Role.FACULTY_HEAD);
        log.info("Creating faculty head: {}", facultyHead.getName());
        return facultyHeadRepository.save(facultyHead);
    }

    @Transactional
    public ClubHead createClubHead(ClubHead clubHead) {
        if (userRepository.existsByEmail(clubHead.getEmail())) {
            throw new IllegalArgumentException("User with email '" + clubHead.getEmail() + "' already exists.");
        }
        clubHead.setRole(Role.CLUB_HEAD);
        log.info("Creating club head: {}", clubHead.getName());
        return clubHeadRepository.save(clubHead);
    }

    @Transactional
    public User assignClub(Long userId, Long clubId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new ClubNotFoundException("Club not found with ID: " + clubId));

        if (user instanceof Student student) {
            student.setClub(club);
            Student saved = studentRepository.save(student);
            log.info("Assigned Club '{}' to Student '{}'", club.getName(), student.getName());
            return saved;
        } else if (user instanceof FacultyHead facultyHead) {
            facultyHead.setClub(club);
            FacultyHead saved = facultyHeadRepository.save(facultyHead);
            log.info("Assigned Club '{}' to Faculty Head '{}'", club.getName(), facultyHead.getName());
            return saved;
        } else if (user instanceof ClubHead clubHead) {
            clubHead.setClub(club);
            ClubHead saved = clubHeadRepository.save(clubHead);
            log.info("Assigned Club '{}' to Club Head '{}'", club.getName(), clubHead.getName());
            return saved;
        } else {
            throw new IllegalArgumentException("Clubs can only be assigned to Students, Faculty Advisors, or Club Heads.");
        }
    }
}
