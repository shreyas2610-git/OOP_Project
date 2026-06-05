package com.clubmanagement.exception;

/**
 * Thrown when a requested event does not exist in the system.
 */
public class EventNotFoundException extends RuntimeException {

    public EventNotFoundException(String message) {
        super(message);
    }
}
