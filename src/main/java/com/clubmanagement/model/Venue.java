package com.clubmanagement.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * Represents a physical venue where events can be held.
 *
 * Used in the Strategy Pattern for venue allocation and in
 * VenueService for conflict detection.
 */
@Entity
@Table(name = "venues")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Venue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Venue name is required")
    @Column(nullable = false, unique = true)
    private String name;

    @Column(length = 300)
    private String location;

    @Min(value = 1, message = "Capacity must be at least 1")
    @Column(nullable = false)
    private Integer capacity;

    @Column(name = "has_projector")
    @JsonProperty("has_projector")
    private Boolean hasProjector;

    @Column(name = "has_ac")
    @JsonProperty("has_ac")
    private Boolean hasAC;

    @Column(name = "has_whiteboard")
    @JsonProperty("has_whiteboard")
    private Boolean hasWhiteboard;
}

