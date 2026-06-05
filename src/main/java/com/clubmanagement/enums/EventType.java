package com.clubmanagement.enums;

/**
 * Categorizes the type of event that a club can organize.
 * Used by the Factory Pattern ({@link com.clubmanagement.factory.EventFactory})
 * to instantiate the correct Event subclass.
 */
public enum EventType {

    WORKSHOP,
    SEMINAR,
    HACKATHON,
    COMPETITION,
    GUEST_LECTURE,
    CULTURAL
}
