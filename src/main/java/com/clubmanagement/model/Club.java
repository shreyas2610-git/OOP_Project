package com.clubmanagement.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a student club within the college.
 *
 * Demonstrates HAS-A (Composition/Aggregation):
 * - Club HAS-MANY Events
 * - Club HAS-MANY Clusters
 * - Club HAS-A ClubHead
 * - Club HAS-A FacultyHead
 *
 * Also demonstrates Collection Framework (List of events, clusters).
 */
@Entity
@Table(name = "clubs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"events", "clusters", "clubHead", "facultyHead"})
public class Club {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Club name is required")
    @Column(nullable = false, unique = true)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "founded_date")
    private LocalDate foundedDate;

    // ─── HAS-A Relationships ───────────────────────────────────

    /**
     * Club HAS-A ClubHead (Aggregation — ClubHead can exist without Club).
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_head_id")
    @JsonIgnore
    private ClubHead clubHead;

    /**
     * Club HAS-A FacultyHead (Aggregation).
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "faculty_head_id")
    @JsonIgnore
    private FacultyHead facultyHead;

    @JsonProperty("club_head_id")
    public Long getClubHeadIdForJson() {
        return clubHead != null ? clubHead.getId() : null;
    }

    @JsonProperty("club_head_id")
    public void setClubHeadIdFromJson(Long id) {
        if (id != null) {
            ClubHead ch = new ClubHead();
            ch.setId(id);
            this.clubHead = ch;
        }
    }

    @JsonProperty("faculty_head_id")
    public Long getFacultyHeadIdForJson() {
        return facultyHead != null ? facultyHead.getId() : null;
    }

    @JsonProperty("faculty_head_id")
    public void setFacultyHeadIdFromJson(Long id) {
        if (id != null) {
            FacultyHead fh = new FacultyHead();
            fh.setId(id);
            this.facultyHead = fh;
        }
    }

    /**
     * Club HAS-MANY Events (Aggregation — events belong to this club).
     * Demonstrates Collection Framework usage.
     */
    @OneToMany(mappedBy = "club", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @Builder.Default
    private List<Event> events = new ArrayList<>();

    /**
     * Club HAS-MANY Clusters (Composition — clusters don't exist without club).
     * Each cluster represents an internal functional team (Finance, Ideation, etc.).
     */
    @OneToMany(mappedBy = "club", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @Builder.Default
    private List<Cluster> clusters = new ArrayList<>();

    // ─── Helper Methods ────────────────────────────────────────

    public void addEvent(Event event) {
        events.add(event);
        event.setClub(this);
    }

    public void addCluster(Cluster cluster) {
        clusters.add(cluster);
        cluster.setClub(this);
    }
}
