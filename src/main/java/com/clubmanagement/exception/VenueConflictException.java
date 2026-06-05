package com.clubmanagement.exception;

/**
 * Thrown when a venue scheduling conflict is detected.
 * Conflict: (newStart < existingEnd) AND (newEnd > existingStart)
 */
public class VenueConflictException extends RuntimeException {

    public VenueConflictException(String message) {
        super(message);
    }
}
