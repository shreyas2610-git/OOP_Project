package com.clubmanagement.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Guest Lecture event type — a talk by an external speaker.
 * Extends the abstract {@link Event} class (Inheritance).
 * Created via {@link com.clubmanagement.factory.EventFactory} (Factory Pattern).
 */
@Entity
@DiscriminatorValue("GUEST_LECTURE")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class GuestLecture extends Event {

    @Column(name = "lecturer_name")
    private String lecturerName;

    @Column(name = "lecturer_bio", length = 500)
    private String lecturerBio;

    @Override
    public String getEventDetails() {
        return String.format("Guest Lecture | Lecturer: %s | Bio: %s",
                lecturerName != null ? lecturerName : "TBD",
                lecturerBio != null ? lecturerBio : "N/A");
    }
}
