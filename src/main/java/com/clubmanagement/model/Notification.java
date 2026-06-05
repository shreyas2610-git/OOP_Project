package com.clubmanagement.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a notification sent to a user regarding an event.
 * Stored in the database and also logged to console (simulated email).
 *
 * Managed by the Singleton {@link com.clubmanagement.singleton.NotificationManager}.
 */
@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"recipient", "event"})
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String message;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "recipient_id", nullable = false)
    @JsonIgnore
    private User recipient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    @JsonIgnore
    private Event event;

    @JsonProperty("recipient_id")
    public Long getRecipientIdForJson() {
        return recipient != null ? recipient.getId() : null;
    }

    @JsonProperty("recipient_id")
    public void setRecipientIdFromJson(Long id) {
        if (id != null) {
            Student s = new Student();
            s.setId(id);
            this.recipient = s;
        }
    }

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

    @Column(name = "sent_at", nullable = false)
    @Builder.Default
    private LocalDateTime sentAt = LocalDateTime.now();

    @Column(name = "is_read")
    @Builder.Default
    private Boolean isRead = false;
}
