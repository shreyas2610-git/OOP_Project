package com.clubmanagement.controller;

import com.clubmanagement.dto.response.ApiResponse;
import com.clubmanagement.model.ClubHead;
import com.clubmanagement.model.FacultyHead;
import com.clubmanagement.model.Student;
import com.clubmanagement.model.User;
import com.clubmanagement.repository.UserRepository;
import com.clubmanagement.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for User operations.
 * Exposes endpoints to retrieve users, create specific user roles, and assign clubs.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final UserService userService;

    /**
     * GET /api/users — Retrieve all users in the system.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        List<User> users = userRepository.findAll();
        return ResponseEntity.ok(
                ApiResponse.success("All users retrieved.", users));
    }

    /**
     * POST /api/users/students — Create a new student.
     */
    @PostMapping("/students")
    public ResponseEntity<ApiResponse<Student>> createStudent(@Valid @RequestBody Student student) {
        Student created = userService.createStudent(student);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Student created successfully.", created));
    }

    /**
     * POST /api/users/faculties — Create a new faculty advisor/head.
     */
    @PostMapping("/faculties")
    public ResponseEntity<ApiResponse<FacultyHead>> createFacultyHead(@Valid @RequestBody FacultyHead facultyHead) {
        FacultyHead created = userService.createFacultyHead(facultyHead);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Faculty advisor created successfully.", created));
    }

    /**
     * POST /api/users/clubheads — Create a new club head.
     */
    @PostMapping("/clubheads")
    public ResponseEntity<ApiResponse<ClubHead>> createClubHead(@Valid @RequestBody ClubHead clubHead) {
        ClubHead created = userService.createClubHead(clubHead);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Club head created successfully.", created));
    }

    /**
     * POST /api/users/{id}/assign-club — Assign a club to a user (Student, FacultyHead, or ClubHead).
     */
    @PostMapping("/{id}/assign-club")
    public ResponseEntity<ApiResponse<User>> assignClub(
            @PathVariable Long id,
            @RequestParam Long clubId) {
        User updated = userService.assignClub(id, clubId);
        return ResponseEntity.ok(
                ApiResponse.success("Club assigned to user successfully.", updated));
    }
}
