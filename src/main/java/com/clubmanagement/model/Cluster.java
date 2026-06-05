package com.clubmanagement.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * Represents an internal functional team within a Club.
 *
 * Examples: Finance, Ideation, Event Management, Public Speaking,
 *           Technical (club-specific).
 *
 * Demonstrates HAS-A (Composition): Cluster belongs to a Club
 * and does not exist independently.
 */
@Entity
@Table(name = "clusters")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "club")
public class Cluster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Cluster name is required")
    @Column(nullable = false)
    private String name;

    @Column(length = 300)
    private String description;

    /**
     * The club this cluster belongs to (Composition).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id", nullable = false)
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
}
