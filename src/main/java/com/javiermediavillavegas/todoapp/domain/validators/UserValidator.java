package com.javiermediavillavegas.todoapp.domain.validators;

import com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Property;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Reason;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Violation;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Every rule about a user's values. The service calls it before creating a user (ARCHITECTURE.md, VALIDATORS). */
public final class UserValidator {

    /** Longest name or surname allowed, in characters. */
    public static final int MAX_LENGTH = 25;

    /**
     * What a name or surname may contain: letters of any language (\p{L}), combining marks for accents written as a
     * letter plus a mark (\p{M}), spaces, hyphens, apostrophes (' and the typographic ’) and periods. So no
     * emojis, digits or other symbols.
     */
    private static final Pattern ALLOWED_CHARACTERS = Pattern.compile("[\\p{L}\\p{M} '’.-]+");

    private UserValidator() {
    }

    /**
     * Checks the name and surname, both already trimmed by the caller.
     *
     * @throws InvalidUserDetailsException listing every problem found, if there is any
     */
    public static void validate(String name, String surname) {
        List<Violation> violations = new ArrayList<>();
        check(Property.NAME, name, violations);
        check(Property.SURNAME, surname, violations);
        if (!violations.isEmpty()) {
            throw new InvalidUserDetailsException(violations, MAX_LENGTH);
        }
    }

    /** A blank value is only BLANK; otherwise its characters and its length are checked independently. */
    private static void check(Property property, String value, List<Violation> violations) {
        if (value.isBlank()) {
            violations.add(new Violation(property, Reason.BLANK));
            return;
        }
        if (!ALLOWED_CHARACTERS.matcher(value).matches()) {
            violations.add(new Violation(property, Reason.INVALID_CHARACTERS));
        }
        if (length(value) > MAX_LENGTH) {
            violations.add(new Violation(property, Reason.TOO_LONG));
        }
    }

    /**
     * Characters as MySQL counts them in a VARCHAR (code points), so a letter outside Unicode's basic plane, such as
     * some rare Chinese characters, counts once (String.length() would count it twice).
     */
    private static int length(String value) {
        return value.codePointCount(0, value.length());
    }
}
