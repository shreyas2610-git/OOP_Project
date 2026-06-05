package com.clubmanagement.model;

import com.clubmanagement.enums.EventStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a formal request to create/approve an event.
 * Tracks the approval lifecycle through multiple levels.
 */
@Entity
@Table(name = "event_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"event", "requestedBy"})
public class EventRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "event_id", nullable = false)
    @JsonIgnore
    private Event event;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "requested_by", nullable = false)
    @JsonIgnore
    private User requestedBy;

    @JsonProperty("event_id")
    public Long getEventIdForJson() {
        return event != null ? event.getId() : null;
    }

    @JsonProperty("event_id")
    public void setEventIdFromJson(Long id) {
        if (id != null) {
            this.event = new Workshop();
            this.event.setId(id);
        }
    }

    @JsonProperty("requested_by")
    public Long getRequestedByIdForJson() {
        return requestedBy != null ? requestedBy.getId() : null;
    }

    @JsonProperty("requested_by")
    public void setRequestedByIdFromJson(Long id) {
        if (id != null) {
            Student s = new Student();
            s.setId(id);
            this.requestedBy = s;
        }
    }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventStatus status;

    @Column(length = 500)
    private String remarks;

    @Column(name = "faculty_remarks", length = 500)
    private String facultyRemarks;

    @Column(name = "venue_remarks", length = 500)
    private String venueRemarks;

    @Column(name = "dean_remarks", length = 500)
    private String deanRemarks;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
