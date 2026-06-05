package com.clubmanagement.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a student's registration for an event.
 *
 * Demonstrates HAS-A:
 * - Registration HAS-A Student (ManyToOne)
 * - Registration HAS-A Event (ManyToOne)
 */
@Entity
@Table(name = "registrations",
       uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "event_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"student", "event"})
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    @JsonIgnore
    private Student student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "event_id", nullable = false)
    @JsonIgnore
    private Event event;

    @JsonProperty("student_id")
    public Long getStudentIdForJson() {
        return student != null ? student.getId() : null;
    }

    @JsonProperty("student_id")
    public void setStudentIdFromJson(Long id) {
        if (id != null) {
            Student s = new Student();
            s.setId(id);
            this.student = s;
        }
    }

    @JsonProperty("event_id")
    public Long getEventIdForJson() {
        return event != null ? event.getId() : null;
    }

    @JsonProperty("event_id")
    public void setEventIdFromJson(Long id) {
        if (id != null) {
            // Since Event is abstract, we can't instantiate it directly.
            // But we can create a concrete placeholder (e.g. Workshop) to hold the ID,
            // or modify Student's event setting. Let's use a Workshop placeholder or custom mapping.
            // Since the service/code only reads the ID, a simple Workshop works.
            this.event = new Workshop();
            this.event.setId(id);
        }
    }

    @Column(name = "registered_at", nullable = false)
    @Builder.Default
    private LocalDateTime registeredAt = LocalDateTime.now();
}
