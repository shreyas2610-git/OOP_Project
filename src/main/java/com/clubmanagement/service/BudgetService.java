package com.clubmanagement.service;

import com.clubmanagement.dto.response.BudgetResponseDTO;
import com.clubmanagement.exception.BudgetExceededException;
import com.clubmanagement.exception.EventNotFoundException;
import com.clubmanagement.model.Budget;
import com.clubmanagement.model.Event;
import com.clubmanagement.repository.BudgetRepository;
import com.clubmanagement.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service layer for Budget operations.
 *
 * Demonstrates:
 * - Budget calculation (computational feature)
 * - Exception Handling (BudgetExceededException)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BudgetService {

    private static final double MAX_BUDGET_LIMIT = 500000.0; // ₹5,00,000

    private final BudgetRepository budgetRepository;
    private final EventRepository eventRepository;

    /**
     * Get budget details for an event.
     */
    public BudgetResponseDTO getBudgetByEventId(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException("Event not found with ID: " + eventId));

        if (event.getBudget() == null || event.getBudget().getId() == null) {
            throw new EventNotFoundException("No budget found for event ID: " + eventId);
        }

        Budget budget = budgetRepository.findById(event.getBudget().getId())
                .orElseThrow(() -> new EventNotFoundException("Budget details not found for ID: " + event.getBudget().getId()));

        return mapToDTO(budget);
    }

    /**
     * Recalculates the total budget and validates it against the limit.
     *
     * @throws BudgetExceededException if total exceeds MAX_BUDGET_LIMIT
     */
    public BudgetResponseDTO recalculateBudget(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException("Event not found with ID: " + eventId));

        if (event.getBudget() == null || event.getBudget().getId() == null) {
            throw new EventNotFoundException("No budget found for event ID: " + eventId);
        }

        Budget budget = budgetRepository.findById(event.getBudget().getId())
                .orElseThrow(() -> new EventNotFoundException("Budget details not found for ID: " + event.getBudget().getId()));

        // Computational feature: calculate total
        Double total = budget.calculateTotalBudget();

        if (total > MAX_BUDGET_LIMIT) {
            throw new BudgetExceededException(
                    "Budget of ₹" + total + " exceeds the maximum limit of ₹" + MAX_BUDGET_LIMIT);
        }

        budgetRepository.save(budget);
        log.info("Budget recalculated for event {}: ₹{}", event.getName(), total);

        return mapToDTO(budget);
    }

    private BudgetResponseDTO mapToDTO(Budget budget) {
        double food = budget.getFoodCost() != null ? budget.getFoodCost() : 0.0;
        double deco = budget.getDecorationCost() != null ? budget.getDecorationCost() : 0.0;
        double guest = budget.getGuestHonorarium() != null ? budget.getGuestHonorarium() : 0.0;
        double printing = budget.getPrintingCost() != null ? budget.getPrintingCost() : 0.0;
        double total = budget.getTotalBudget() != null ? budget.getTotalBudget() : 0.0;
        double misc = total - (food + deco + guest + printing);

        return BudgetResponseDTO.builder()
                .id(budget.getId())
                .foodCost(budget.getFoodCost())
                .decorationCost(budget.getDecorationCost())
                .guestHonorarium(budget.getGuestHonorarium())
                .printingCost(budget.getPrintingCost())
                .miscellaneousCost(misc)
                .totalBudget(budget.getTotalBudget())
                .approved(budget.getApproved())
                .build();
    }
}
