package com.clubmanagement.model;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Represents the budget breakdown for an event.
 *
 * Demonstrates:
 * - HAS-A (Composition): Budget belongs to an Event and doesn't exist independently.
 * - Computational Feature: calculateTotalBudget() computes the sum of all costs.
 */
@Entity
@Table(name = "budgets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "food_cost")
    @Builder.Default
    private Double foodCost = 0.0;

    @Column(name = "decoration_cost")
    @Builder.Default
    private Double decorationCost = 0.0;

    @Column(name = "guest_honorarium")
    @Builder.Default
    private Double guestHonorarium = 0.0;

    @Column(name = "printing_cost")
    @Builder.Default
    private Double printingCost = 0.0;

    @Column(name = "miscellaneous_cost")
    @Builder.Default
    @JsonIgnore
    private Double miscellaneousCost = 0.0;

    @Column(name = "total_budget")
    private Double totalBudget;

    @Column(name = "approved")
    @Builder.Default
    private Boolean approved = false;

    // ─── Computational Feature ─────────────────────────────────

    /**
     * Calculates and sets the total budget by summing all cost components.
     *
     * @return the computed total budget
     */
    public Double calculateTotalBudget() {
        this.totalBudget = safeValue(foodCost)
                + safeValue(decorationCost)
                + safeValue(guestHonorarium)
                + safeValue(printingCost)
                + safeValue(miscellaneousCost);
        return this.totalBudget;
    }

    private Double safeValue(Double value) {
        return value != null ? value : 0.0;
    }
}
