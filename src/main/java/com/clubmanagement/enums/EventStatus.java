package com.clubmanagement.enums;

/**
 * Represents the lifecycle status of an event through the multi-level
 * approval workflow.
 *
 * Flow: PENDING_FACULTY_APPROVAL → PENDING_INFO_CELL → PENDING_DEAN_APPROVAL → APPROVED
 *       (may branch to VENUE_REJECTED or REJECTED at any step)
 */
public enum EventStatus {

    PENDING_FACULTY_APPROVAL,
    PENDING_INFO_CELL,
    VENUE_REJECTED,
    PENDING_DEAN_APPROVAL,
    APPROVED,
    REJECTED,
    COMPLETED
}
