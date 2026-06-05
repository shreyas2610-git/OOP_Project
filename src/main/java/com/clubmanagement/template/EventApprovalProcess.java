package com.clubmanagement.template;

import com.clubmanagement.model.EventRequest;

/**
 * TEMPLATE METHOD PATTERN: Defines the skeleton of the event approval
 * workflow algorithm, deferring specific steps to subclasses.
 *
 * Template Method: {@link #processRequest(EventRequest)}
 *
 * The algorithm consists of these steps (in order):
 * 1. Validate the request
 * 2. Faculty Approval
 * 3. Venue Allocation
 * 4. Dean Approval
 * 5. Budget Release
 * 6. Finalize Registration (open for student sign-ups)
 *
 * Demonstrates:
 * - Template Method Design Pattern
 * - Abstract Classes (subclasses override specific steps)
 * - final keyword (template method cannot be overridden)
 */
public abstract class EventApprovalProcess {

    /**
     * Template Method — defines the fixed order of the approval workflow.
     * Declared final so subclasses cannot change the algorithm structure.
     *
     * @param request the event request to process
     */
    public final void processRequest(EventRequest request) {
        validateRequest(request);
        facultyApproval(request);
        venueAllocation(request);
        deanApproval(request);
        releaseBudget(request);
        finalizeRegistration(request);
    }

    /**
     * Step 1: Validate that the request has all required fields.
     */
    protected abstract void validateRequest(EventRequest request);

    /**
     * Step 2: Process faculty head approval.
     */
    protected abstract void facultyApproval(EventRequest request);

    /**
     * Step 3: Allocate/check venue availability.
     */
    protected abstract void venueAllocation(EventRequest request);

    /**
     * Step 4: Process Dean Student Welfare approval.
     */
    protected abstract void deanApproval(EventRequest request);

    /**
     * Step 5: Release the event budget.
     */
    protected abstract void releaseBudget(EventRequest request);

    /**
     * Step 6: Open the event for student registrations.
     */
    protected abstract void finalizeRegistration(EventRequest request);
}
