package com.javiermediavillavegas.todoapp.domain.exception;

import java.util.List;

/**
 * Thrown when a task's details break the rules about their values (TaskValidator). Lists every problem at once, in
 * domain terms (which property, which reason), with no HTTP information: the controller's exception handler turns it
 * into a 400 VALIDATION_FAILED response.
 */
// Exceptions are Serializable only because Throwable is. The app never uses Java serialization, so a
// serialVersionUID or serializable fields would protect nothing.
@SuppressWarnings("serial")
public class InvalidTaskDetailsException extends RuntimeException {

    private final List<Violation> violations;
    private final int maxTitleLength;
    private final int maxDescriptionLength;

    /**
     * @param maxTitleLength       the longest title allowed, in characters: what a TOO_LONG title exceeded
     * @param maxDescriptionLength the same for the description
     */
    public InvalidTaskDetailsException(List<Violation> violations, int maxTitleLength, int maxDescriptionLength) {
        if (violations.isEmpty()) {
            throw new IllegalArgumentException("Invalid task details need at least one violation");
        }
        super("Invalid task details: " + violations);
        this.violations = List.copyOf(violations);
        this.maxTitleLength = maxTitleLength;
        this.maxDescriptionLength = maxDescriptionLength;
    }

    public List<Violation> violations() {
        return violations;
    }

    /** The longest value allowed for a property, in characters. */
    public int maxLength(Property property) {
        return switch (property) {
            case TITLE -> maxTitleLength;
            case DESCRIPTION -> maxDescriptionLength;
        };
    }

    /** One problem with one of the task's details. */
    public record Violation(Property property, Reason reason) {
    }

    /** The task's details that have rules. */
    public enum Property {
        TITLE,
        DESCRIPTION
    }

    /** What is wrong with a detail. */
    public enum Reason {
        /** Empty, or only whitespace. */
        BLANK,
        /** Longer than allowed. */
        TOO_LONG,
        /** Contains a character that is not allowed, e.g. a control character. */
        INVALID_CHARACTERS
    }
}
