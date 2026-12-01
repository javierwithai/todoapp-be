package com.javiermediavillavegas.todoapp.domain.validators;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * The rules every text value shares (not blank, allowed characters, maximum length), so each model's validator only
 * states its own limits and characters.
 */
final class TextRules {

    private TextRules() {
    }

    /** What can be wrong with a text. Each validator translates it into the reasons of its own domain exception. */
    enum Problem {
        BLANK,
        INVALID_CHARACTERS,
        TOO_LONG
    }

    /**
     * Checks a value already trimmed by the caller. A blank value is only BLANK; otherwise its characters and its length
     * are checked independently.
     *
     * @param allowedCharacters matches the whole of a value that has only allowed characters
     * @param maxLength         in characters, as MySQL counts them
     */
    static List<Problem> check(String value, Pattern allowedCharacters, int maxLength) {
        if (value.isBlank()) {
            return List.of(Problem.BLANK);
        }
        List<Problem> problems = new ArrayList<>();
        if (!allowedCharacters.matcher(value).matches()) {
            problems.add(Problem.INVALID_CHARACTERS);
        }
        if (length(value) > maxLength) {
            problems.add(Problem.TOO_LONG);
        }
        return problems;
    }

    /**
     * Characters as MySQL counts them in a VARCHAR (code points), so a letter outside Unicode's basic plane, such as
     * some rare Chinese characters, counts once (String.length() would count it twice).
     */
    private static int length(String value) {
        return value.codePointCount(0, value.length());
    }
}
