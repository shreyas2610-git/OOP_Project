package com.clubmanagement.dto.request;

import lombok.*;

/**
 * DTO for venue approval/rejection decisions by Info Cell.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VenueDecisionDTO {

    private Long venueId;
    private String remarks;
}
