package com.clubmanagement.model;

import com.clubmanagement.enums.Role;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

/**
 * Represents the head/lead of a student club.
 * Extends the abstract {@link User} class (Inheritance).
 *
 * HAS-A relationship: ClubHead HAS-A Club (composition).
 */
@Entity
@DiscriminatorValue("CLUB_HEAD")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true, exclude = "club")
public class ClubHead extends User {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id")
    @JsonIgnore
    private Club club;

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

    public ClubHead(String name, String email, String phone) {
        super(null, name, email, phone, Role.CLUB_HEAD);
    }
}
