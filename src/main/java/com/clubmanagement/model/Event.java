package com.clubmanagement.model;

import com.clubmanagement.enums.EventStatus;
import com.clubmanagement.enums.EventType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class for all event types in the system.
 *
 * Demonstrates:
 * - Abstract Classes (cannot be instantiated directly)
 * - Inheritance (Workshop, Seminar, etc. extend this)
 * - HAS-A Relationships:
 *     Event HAS-A Venue (ManyToOne)
 *     Event HAS-A Budget (OneToOne — Composition)
 *     Event HAS-MANY Registrations
 *     Event HAS-MANY Notifications
 * - Collection Framework (List of registrations, notifications)
 * - JPA Single Table Inheritance
 *
 * Factory Pattern: instances are created via {@link com.clubmanagement.factory.EventFactory}.
 */
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@Entity
@Table(name = "events")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "event_category", discriminatorType = DiscriminatorType.STRING)
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "event_category",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Workshop.class, name = "WORKSHOP"),
        @JsonSubTypes.Type(value = Seminar.class, name = "SEMINAR"),
        @JsonSubTypes.Type(value = Hackathon.class, name = "HACKATHON"),
        @JsonSubTypes.Type(value = Competition.class, name = "COMPETITION"),
        @JsonSubTypes.Type(value = GuestLecture.class, name = "GUEST_LECTURE"),
        @JsonSubTypes.Type(value = CulturalEvent.class, name = "CULTURAL")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"venue", "budget", "club", "registrations", "notifications"})
public abstract class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Event name is required")
    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @NotNull(message = "Event date is required")
    @Column(nullable = false)
    private LocalDate date;

    @NotNull(message = "Start time is required")
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private EventType eventType;

    @Column(name = "expected_participants")
    private Integer expectedParticipants;

    @Column(name = "chief_guest_required")
    private Boolean chiefGuestRequired;

    // ─── HAS-A Relationships ───────────────────────────────────

    /**
     * Event HAS-A Venue (Aggregation — venue exists independently).
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "venue_id")
    @JsonIgnore
    private Venue venue;

    /**
     * Event HAS-A Budget (Composition — budget is owned by this event).
     */
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "budget_id")
    @JsonIgnore
    private Budget budget;

    /**
     * Event belongs to a Club.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id")
    @JsonIgnore
    private Club club;

    @JsonProperty("venue_id")
    public Long getVenueIdForJson() {
        return venue != null ? venue.getId() : null;
    }

    @JsonProperty("venue_id")
    public void setVenueIdFromJson(Long id) {
        if (id != null) {
            this.venue = Venue.builder().id(id).build();
        }
    }

    @JsonProperty("budget_id")
    public Long getBudgetIdForJson() {
        return budget != null ? budget.getId() : null;
    }

    @JsonProperty("budget_id")
    public void setBudgetIdFromJson(Long id) {
        if (id != null) {
            this.budget = Budget.builder().id(id).build();
        }
    }

    @JsonProperty("club_id")
    public Long getClubIdForJson() {
        return club != null ? club.getId() : null;
    }

    @JsonProperty("club_id")
    public void setClubIdFromJson(Long id) {
        if (id != null) {
            this.club = Club.builder().id(id).build();
        }
    }

    /**
     * Event HAS-MANY Registrations (Collection Framework).
     */
    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Registration> registrations = new ArrayList<>();

    /**
     * Event HAS-MANY Notifications.
     */
    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Notification> notifications = new ArrayList<>();

    // ─── Abstract Method ───────────────────────────────────────

    /**
     * Returns a description of the event's specific attributes.
     * Each subclass provides its own implementation (Runtime Polymorphism).
     *
     * @return event-specific detail string
     */
    @JsonIgnore
    public abstract String getEventDetails();
}
