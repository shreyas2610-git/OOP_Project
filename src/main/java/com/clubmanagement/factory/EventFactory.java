package com.clubmanagement.factory;

import com.clubmanagement.enums.EventType;
import com.clubmanagement.model.*;

/**
 * FACTORY PATTERN: Creates the correct Event subclass based on the EventType.
 *
 * This demonstrates:
 * - Factory Design Pattern (creational pattern)
 * - Runtime Polymorphism (the returned type is always Event, but the
 *   concrete instance varies based on the input)
 * - Java 21 switch expression (enhanced switch)
 *
 * Usage:
 * <pre>
 *     Event event = EventFactory.createEvent(EventType.WORKSHOP);
 *     // Returns a Workshop instance cast as Event
 * </pre>
 */
public class EventFactory {

    /**
     * Creates and returns the appropriate Event subclass based on the given type.
     *
     * @param eventType the type of event to create
     * @return a new instance of the corresponding Event subclass
     * @throws IllegalArgumentException if the event type is unknown
     */
    public static Event createEvent(EventType eventType) {
        // Java 21 enhanced switch expression — no break statements needed
        return switch (eventType) {
            case WORKSHOP      -> new Workshop();
            case SEMINAR       -> new Seminar();
            case HACKATHON     -> new Hackathon();
            case COMPETITION   -> new Competition();
            case GUEST_LECTURE -> new GuestLecture();
            case CULTURAL      -> new CulturalEvent();
        };
    }
}
