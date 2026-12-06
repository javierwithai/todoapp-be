package com.javiermediavillavegas.todoapp.domain.validators;

import com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Property;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Reason;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Violation;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Every rule about a task's values. The service calls it before creating a task (ARCHITECTURE.md, VALIDATORS). */
public final class TaskValidator {

    /** Longest title allowed, in characters. */
    public static final int MAX_TITLE_LENGTH = 100;

    /** Longest description allowed, in characters. */
    public static final int MAX_DESCRIPTION_LENGTH = 1000;

    /**
     * What a title may contain: anything but control characters (\p{Cc}), unpaired surrogates (\p{Cs}, which MySQL
     * cannot store) and the Unicode line and paragraph separators (\p{Zl}, \p{Zp}). So it is a single line.
     */
    private static final Pattern TITLE_CHARACTERS = Pattern.compile("[^\\p{Cc}\\p{Cs}\\p{Zl}\\p{Zp}]*");

    /** What a description may contain: as a title, but with line breaks (the separators too) and tabs. */
    private static final Pattern DESCRIPTION_CHARACTERS = Pattern.compile("[\\n\\r\\t[^\\p{Cc}\\p{Cs}]]*");

    private TaskValidator() {
    }

    /**
     * Checks the title and description, both already trimmed by the caller.
     *
     * @throws InvalidTaskDetailsException listing every problem found, if there is any
     */
    public static void validate(String title, String description) {
        List<Violation> violations = new ArrayList<>();
        check(Property.TITLE, title, TITLE_CHARACTERS, MAX_TITLE_LENGTH, violations);
        check(Property.DESCRIPTION, description, DESCRIPTION_CHARACTERS, MAX_DESCRIPTION_LENGTH, violations);
        if (!violations.isEmpty()) {
            throw new InvalidTaskDetailsException(violations, MAX_TITLE_LENGTH, MAX_DESCRIPTION_LENGTH);
        }
    }

    private static void check(
            Property property, String value, Pattern allowedCharacters, int maxLength, List<Violation> violations) {
        TextRules.check(value, allowedCharacters, maxLength)
                .forEach(problem -> violations.add(new Violation(property, reason(problem))));
    }

    private static Reason reason(TextRules.Problem problem) {
        return switch (problem) {
            case BLANK -> Reason.BLANK;
            case INVALID_CHARACTERS -> Reason.INVALID_CHARACTERS;
            case TOO_LONG -> Reason.TOO_LONG;
        };
    }
}
