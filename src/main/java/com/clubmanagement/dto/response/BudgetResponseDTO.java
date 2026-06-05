package com.clubmanagement.dto.response;

import lombok.*;

/**
 * Response DTO for budget data.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BudgetResponseDTO {

    private Long id;
    private Double foodCost;
    private Double decorationCost;
    private Double guestHonorarium;
    private Double printingCost;
    private Double miscellaneousCost;
    private Double totalBudget;
    private Boolean approved;
}
