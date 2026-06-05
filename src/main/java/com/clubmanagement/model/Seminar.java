package com.clubmanagement.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Seminar event type — a lecture/talk-based session.
 * Extends the abstract {@link Event} class (Inheritance).
 * Created via {@link com.clubmanagement.factory.EventFactory} (Factory Pattern).
 */
@Entity
@DiscriminatorValue("SEMINAR")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class Seminar extends Event {

    @Column(name = "topic_area")
    private String topicArea;

    @Column(name = "speaker_count")
    private Integer speakerCount;

    @Override
    public String getEventDetails() {
        return String.format("Seminar | Topic: %s | Speakers: %d",
                topicArea != null ? topicArea : "N/A",
                speakerCount != null ? speakerCount : 0);
    }
}
