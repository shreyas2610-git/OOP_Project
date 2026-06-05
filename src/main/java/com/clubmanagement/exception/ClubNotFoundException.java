package com.clubmanagement.exception;

/**
 * Thrown when a requested club does not exist in the system.
 */
public class ClubNotFoundException extends RuntimeException {

    public ClubNotFoundException(String message) {
        super(message);
    }
}
