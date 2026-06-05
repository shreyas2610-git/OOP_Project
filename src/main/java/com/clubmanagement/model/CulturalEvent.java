package com.clubmanagement.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Cultural event type — performances, exhibitions, cultural programs.
 * Extends the abstract {@link Event} class (Inheritance).
 * Created via {@link com.clubmanagement.factory.EventFactory} (Factory Pattern).
 */
@Entity
@DiscriminatorValue("CULTURAL")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class CulturalEvent extends Event {

    @Column(name = "performance_type")
    private String performanceType;

    @Column(name = "equipment_needed", length = 500)
    private String equipmentNeeded;

    @Override
    public String getEventDetails() {
        return String.format("Cultural Event | Performance: %s | Equipment: %s",
                performanceType != null ? performanceType : "General",
                equipmentNeeded != null ? equipmentNeeded : "None");
    }
}
