package com.clubmanagement.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Competition event type — a contest with prizes.
 * Extends the abstract {@link Event} class (Inheritance).
 * Created via {@link com.clubmanagement.factory.EventFactory} (Factory Pattern).
 */
@Entity
@DiscriminatorValue("COMPETITION")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class Competition extends Event {

    @Column(name = "prize_pool")
    private Double prizePool;

    @Column(name = "max_teams")
    private Integer maxTeams;

    @Column(name = "rules_document", length = 500)
    private String rulesDocument;

    @Override
    public String getEventDetails() {
        return String.format("Competition | Prize Pool: ₹%.2f | Max Teams: %d | Rules: %s",
                prizePool != null ? prizePool : 0.0,
                maxTeams != null ? maxTeams : 0,
                rulesDocument != null ? rulesDocument : "N/A");
    }
}
