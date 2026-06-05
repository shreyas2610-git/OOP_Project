package com.clubmanagement.exception;

/**
 * Thrown when an event's budget exceeds the allowed limit.
 */
public class BudgetExceededException extends RuntimeException {

    public BudgetExceededException(String message) {
        super(message);
    }
}
