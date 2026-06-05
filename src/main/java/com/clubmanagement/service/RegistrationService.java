package com.clubmanagement.service;

import com.clubmanagement.dto.request.RegistrationRequestDTO;
import com.clubmanagement.dto.response.RegistrationResponseDTO;
import com.clubmanagement.enums.EventStatus;
import com.clubmanagement.exception.EventNotFoundException;
import com.clubmanagement.exception.UnauthorizedActionException;
import com.clubmanagement.exception.UserNotFoundException;
import com.clubmanagement.model.Event;
import com.clubmanagement.model.Registration;
import com.clubmanagement.model.Student;
import com.clubmanagement.repository.EventRepository;
import com.clubmanagement.repository.RegistrationRepository;
import com.clubmanagement.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for student event registrations.
 *
 * Demonstrates:
 * - Stream API and Lambda Expressions
 * - Exception Handling
 * - HAS-A relationships (Registration HAS-A Student, HAS-A Event)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final StudentRepository studentRepository;
    private final EventRepository eventRepository;
    private final NotificationService notificationService;

    /**
     * Registers a student for an event.
     * Only APPROVED events accept registrations.
     */
    @Transactional
    public RegistrationResponseDTO registerStudent(RegistrationRequestDTO dto) {
        // Validate student
        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new UserNotFoundException(
                        "Student not found with ID: " + dto.getStudentId()));

        // Validate event
        Event event = eventRepository.findById(dto.getEventId())
                .orElseThrow(() -> new EventNotFoundException(
                        "Event not found with ID: " + dto.getEventId()));

        // Only approved events accept registrations
        if (event.getStatus() != EventStatus.APPROVED) {
            throw new UnauthorizedActionException(
                    "Cannot register for event '" + event.getName()
                            + "'. Event status is " + event.getStatus()
                            + ". Only APPROVED events accept registrations.");
        }

        // Check for duplicate registration
        if (registrationRepository.findByStudentIdAndEventId(
                dto.getStudentId(), dto.getEventId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Student '" + student.getName()
                            + "' is already registered for event '" + event.getName() + "'.");
        }

        // Create registration (HAS-A Student, HAS-A Event)
        Registration registration = Registration.builder()
                .student(student)
                .event(event)
                .registeredAt(LocalDateTime.now())
                .build();

        Registration saved = registrationRepository.save(registration);

        // Notify student
        notificationService.sendNotification(
                student.getId(),
                "✅ You have been registered for '" + event.getName()
                        + "' on " + event.getDate() + ".",
                event.getId()
        );

        log.info("Student {} registered for event {}", student.getName(), event.getName());
        return mapToDTO(saved);
    }

    /**
     * Get all registrations for an event.
     * Demonstrates Stream API + Lambda (method reference).
     */
    public List<RegistrationResponseDTO> getRegistrationsByEvent(Long eventId) {
        return registrationRepository.findByEventId(eventId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get all registrations for a student.
     */
    public List<RegistrationResponseDTO> getRegistrationsByStudent(Long studentId) {
        return registrationRepository.findByStudentId(studentId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get registration count for an event.
     */
    public long getRegistrationCount(Long eventId) {
        return registrationRepository.countByEventId(eventId);
    }

    private RegistrationResponseDTO mapToDTO(Registration reg) {
        Student student = reg.getStudent();
        if (student != null && (student.getName() == null || student.getEmail() == null)) {
            student = studentRepository.findById(student.getId()).orElse(student);
        }

        Event event = reg.getEvent();
        if (event != null && event.getName() == null) {
            event = eventRepository.findById(event.getId()).orElse(event);
        }

        return RegistrationResponseDTO.builder()
                .id(reg.getId())
                .studentId(student != null ? student.getId() : null)
                .studentName(student != null ? student.getName() : null)
                .studentEmail(student != null ? student.getEmail() : null)
                .enrollmentNumber(student != null ? student.getEnrollmentNumber() : null)
                .eventId(event != null ? event.getId() : null)
                .eventName(event != null ? event.getName() : null)
                .registeredAt(reg.getRegisteredAt())
                .build();
    }
}
