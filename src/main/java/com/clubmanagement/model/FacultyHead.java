package com.clubmanagement.model;

import com.clubmanagement.enums.Role;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

/**
 * Represents the faculty advisor / head assigned to a student club.
 * Extends the abstract {@link User} class (Inheritance).
 *
 * HAS-A relationship: FacultyHead HAS-A Club (composition).
 * The Faculty Head is the first-level approver in the event workflow.
 */
@Entity
@DiscriminatorValue("FACULTY_HEAD")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true, exclude = "club")
public class FacultyHead extends User {

    @Column(name = "fh_department")
    private String department;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fh_club_id")
    @JsonIgnore
    private Club club;

    @JsonProperty("fh_club_id")
    public Long getClubIdForJson() {
        return club != null ? club.getId() : null;
    }

    @JsonProperty("fh_club_id")
    public void setClubIdFromJson(Long id) {
        if (id != null) {
            this.club = Club.builder().id(id).build();
        }
    }

    public FacultyHead(String name, String email, String phone, String department) {
        super(null, name, email, phone, Role.FACULTY_HEAD);
        this.department = department;
    }
}
