package com.clubmanagement.model;

import com.clubmanagement.enums.Role;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

/**
 * Represents a student user who can register for events.
 * Extends the abstract {@link User} class (Inheritance).
 */
@Entity
@DiscriminatorValue("STUDENT")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class Student extends User {

    @Column(name = "enrollment_number")
    private String enrollmentNumber;

    @Column(name = "department")
    private String department;

    @Column(name = "year_of_study")
    @JsonProperty("year")
    private Integer yearOfStudy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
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

    public Student(String name, String email, String phone,
                   String enrollmentNumber, String department, Integer yearOfStudy) {
        super(null, name, email, phone, Role.STUDENT);
        this.enrollmentNumber = enrollmentNumber;
        this.department = department;
        this.yearOfStudy = yearOfStudy;
    }
}

