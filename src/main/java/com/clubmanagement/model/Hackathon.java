package com.clubmanagement.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Hackathon event type — an extended coding/building marathon.
 * Extends the abstract {@link Event} class (Inheritance).
 * Created via {@link com.clubmanagement.factory.EventFactory} (Factory Pattern).
 */
@Entity
@DiscriminatorValue("HACKATHON")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class Hackathon extends Event {

    @Column(name = "duration_hours")
    private Integer durationHours;

    @Column(name = "tech_stack", length = 500)
    private String techStack;

    @Column(name = "hack_max_team_size")
    private Integer maxTeamSize;

    @Override
    public String getEventDetails() {
        return String.format("Hackathon | Duration: %d hrs | Tech Stack: %s | Max Team Size: %d",
                durationHours != null ? durationHours : 0,
                techStack != null ? techStack : "Open",
                maxTeamSize != null ? maxTeamSize : 0);
    }
}
