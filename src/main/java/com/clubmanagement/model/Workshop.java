package com.clubmanagement.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Workshop event type — a hands-on session with limited team sizes.
 * Extends the abstract {@link Event} class (Inheritance).
 * Created via {@link com.clubmanagement.factory.EventFactory} (Factory Pattern).
 */
@Entity
@DiscriminatorValue("WORKSHOP")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class Workshop extends Event {

    @Column(name = "max_team_size")
    private Integer maxTeamSize;

    @Column(name = "tools_required", length = 500)
    private String toolsRequired;

    /**
     * Runtime Polymorphism: each Event subclass returns its own details.
     */
    @Override
    public String getEventDetails() {
        return String.format("Workshop | Max Team Size: %d | Tools: %s",
                maxTeamSize != null ? maxTeamSize : 0,
                toolsRequired != null ? toolsRequired : "N/A");
    }
}
