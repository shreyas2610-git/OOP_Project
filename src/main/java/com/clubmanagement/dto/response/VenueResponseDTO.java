package com.clubmanagement.dto.response;

import lombok.*;

/**
 * Response DTO for venue data.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VenueResponseDTO {

    private Long id;
    private String name;
    private String location;
    private Integer capacity;
    private Boolean hasProjector;
    private Boolean hasAC;
    private Boolean hasWhiteboard;
    private Boolean available;
    private Double priorityScore;
}
