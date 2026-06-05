package com.clubmanagement.exception;

/**
 * Thrown when a requested user does not exist in the system.
 */
public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String message) {
        super(message);
    }
}
