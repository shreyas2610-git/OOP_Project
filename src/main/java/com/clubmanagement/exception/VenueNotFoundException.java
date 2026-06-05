package com.clubmanagement.exception;

/**
 * Thrown when a requested venue does not exist in the system.
 */
public class VenueNotFoundException extends RuntimeException {

    public VenueNotFoundException(String message) {
        super(message);
    }
}
