package com.clubmanagement.service;

/**
 * Interface for entities that participate in the approval workflow.
 * Demonstrates the Interface concept in OOP.
 *
 * Implemented by services handling event approvals at various levels
 * (Faculty, Info Cell, Dean).
 */
public interface Approvable {

    /**
     * Approve the entity identified by the given ID.
     *
     * @param id     the ID of the entity to approve
     * @param remarks optional remarks/comments for the approval
     */
    void approve(Long id, String remarks);

    /**
     * Reject the entity identified by the given ID.
     *
     * @param id     the ID of the entity to reject
     * @param remarks reason for rejection
     */
    void reject(Long id, String remarks);
}
