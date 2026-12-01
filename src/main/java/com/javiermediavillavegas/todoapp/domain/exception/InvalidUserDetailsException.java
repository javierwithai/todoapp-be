package com.javiermediavillavegas.todoapp.domain.exception;

import java.util.List;

/**
 * Thrown when a user's details break the rules about their values (UserValidator). Lists every problem at once, in
 * domain terms (which property, which reason), with no HTTP information: the controller's exception handler turns it
 * into a 400 VALIDATION_FAILED response.
 */
// Exceptions are Serializable only because Throwable is. The app never uses Java serialization, so a
// serialVersionUID or serializable fields would protect nothing.
@SuppressWarnings("serial")
public class InvalidUserDetailsException extends RuntimeException {

    private final List<Violation> violations;
    private final int maxLength;

    /** @param maxLength the longest value allowed, in characters: what a TOO_LONG value exceeded */
    public InvalidUserDetailsException(List<Violation> violations, int maxLength) {
        if (violations.isEmpty()) {
            throw new IllegalArgumentException("Invalid user details need at least one violation");
        }
        super("Invalid user details: " + violations);
        this.violations = List.copyOf(violations);
        this.maxLength = maxLength;
    }

    public List<Violation> violations() {
        return violations;
    }

    public int maxLength() {
        return maxLength;
    }

    /** One problem with one of the user's details. */
    public record Violation(Property property, Reason reason) {
    }

    /** The user's details that have rules. */
    public enum Property {
        NAME,
        SURNAME
    }

    /** What is wrong with a detail. */
    public enum Reason {
        /** Empty, or only whitespace. */
        BLANK,
        /** Longer than allowed. */
        TOO_LONG,
        /** Contains a character that is not allowed, e.g. an emoji or a digit. */
        INVALID_CHARACTERS
    }
}
