package com.clubmanagement.controller;

import com.clubmanagement.dto.request.RegistrationRequestDTO;
import com.clubmanagement.dto.response.ApiResponse;
import com.clubmanagement.dto.response.RegistrationResponseDTO;
import com.clubmanagement.service.RegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for student event registrations.
 */
@RestController
@RequestMapping("/api/registrations")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationService registrationService;

    /**
     * POST /api/registrations/register — Register a student for an event.
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegistrationResponseDTO>> register(
            @Valid @RequestBody RegistrationRequestDTO dto) {

        RegistrationResponseDTO registration = registrationService.registerStudent(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Student registered successfully.", registration));
    }

    /**
     * GET /api/registrations/event/{eventId} — Get all registrations for an event.
     */
    @GetMapping("/event/{eventId}")
    public ResponseEntity<ApiResponse<List<RegistrationResponseDTO>>> getByEvent(
            @PathVariable Long eventId) {

        List<RegistrationResponseDTO> registrations =
                registrationService.getRegistrationsByEvent(eventId);
        return ResponseEntity.ok(
                ApiResponse.success("Registrations retrieved.", registrations));
    }

    /**
     * GET /api/registrations/student/{studentId} — Get all registrations for a student.
     */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<RegistrationResponseDTO>>> getByStudent(
            @PathVariable Long studentId) {

        List<RegistrationResponseDTO> registrations =
                registrationService.getRegistrationsByStudent(studentId);
        return ResponseEntity.ok(
                ApiResponse.success("Student registrations retrieved.", registrations));
    }

    /**
     * GET /api/registrations/count/{eventId} — Get registration count for an event.
     */
    @GetMapping("/count/{eventId}")
    public ResponseEntity<ApiResponse<Long>> getCount(@PathVariable Long eventId) {
        long count = registrationService.getRegistrationCount(eventId);
        return ResponseEntity.ok(
                ApiResponse.success("Registration count retrieved.", count));
    }
}
