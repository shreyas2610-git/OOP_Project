package com.clubmanagement.template;

import com.clubmanagement.enums.EventStatus;
import com.clubmanagement.model.EventRequest;
import lombok.extern.slf4j.Slf4j;

/**
 * TEMPLATE METHOD PATTERN — Concrete implementation of the event
 * approval workflow.
 *
 * Each step logs the action and updates the request status.
 * In the full application flow, individual steps are triggered
 * by separate API calls; this class demonstrates the complete
 * pipeline structure.
 *
 * Demonstrates:
 * - Template Method Pattern (concrete class)
 * - Inheritance (extends EventApprovalProcess)
 */
@Slf4j
public class StandardEventApproval extends EventApprovalProcess {

    @Override
    protected void validateRequest(EventRequest request) {
        log.info("═══════════════════════════════════════════════════════");
        log.info("STEP 1: Validating Event Request [ID: {}]", request.getId());

        if (request.getEvent() == null) {
            throw new IllegalArgumentException("Event request must have an associated event.");
        }
        if (request.getEvent().getName() == null || request.getEvent().getName().isBlank()) {
            throw new IllegalArgumentException("Event name is required.");
        }
        if (request.getEvent().getDate() == null) {
            throw new IllegalArgumentException("Event date is required.");
        }

        log.info("✓ Validation passed for event: {}", request.getEvent().getName());
    }

    @Override
    protected void facultyApproval(EventRequest request) {
        log.info("───────────────────────────────────────────────────────");
        log.info("STEP 2: Faculty Head Approval");
        log.info("  Event: {}", request.getEvent().getName());
        log.info("  Requested by: {}", request.getRequestedBy().getName());

        // In the actual flow, this status is set via the Faculty API endpoint.
        // Here we demonstrate the template step.
        request.setStatus(EventStatus.PENDING_INFO_CELL);
        log.info("✓ Faculty approved → Status: PENDING_INFO_CELL");
    }

    @Override
    protected void venueAllocation(EventRequest request) {
        log.info("───────────────────────────────────────────────────────");
        log.info("STEP 3: Venue Allocation / Info Cell Check");
        log.info("  Requested Venue: {}",
                request.getEvent().getVenue() != null
                        ? request.getEvent().getVenue().getName()
                        : "Not yet assigned");

        request.setStatus(EventStatus.PENDING_DEAN_APPROVAL);
        log.info("✓ Venue approved → Status: PENDING_DEAN_APPROVAL");
    }

    @Override
    protected void deanApproval(EventRequest request) {
        log.info("───────────────────────────────────────────────────────");
        log.info("STEP 4: Dean Student Welfare Approval");
        log.info("  Event: {}", request.getEvent().getName());
        log.info("  Budget: ₹{}",
                request.getEvent().getBudget() != null
                        ? request.getEvent().getBudget().getTotalBudget()
                        : "N/A");

        request.setStatus(EventStatus.APPROVED);
        log.info("✓ Dean approved → Status: APPROVED");
    }

    @Override
    protected void releaseBudget(EventRequest request) {
        log.info("───────────────────────────────────────────────────────");
        log.info("STEP 5: Budget Release");

        if (request.getEvent().getBudget() != null) {
            request.getEvent().getBudget().setApproved(true);
            log.info("✓ Budget of ₹{} released.",
                    request.getEvent().getBudget().getTotalBudget());
        } else {
            log.info("⚠ No budget associated with this event.");
        }
    }

    @Override
    protected void finalizeRegistration(EventRequest request) {
        log.info("───────────────────────────────────────────────────────");
        log.info("STEP 6: Finalize — Event open for registration!");
        log.info("  Event '{}' is now APPROVED and accepting registrations.",
                request.getEvent().getName());
        log.info("═══════════════════════════════════════════════════════");
    }
}
