package com.javiermediavillavegas.todoapp.domain.validators;

import com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Violation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Property.DESCRIPTION;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Property.TITLE;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Reason.BLANK;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Reason.INVALID_CHARACTERS;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Reason.TOO_LONG;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

/** Unit test of {@link TaskValidator}: the rules about a task's title and description. */
class TaskValidatorTest {

    // U+1F95B, a glass of milk: one character written with two UTF-16 units.
    private static final String EMOJI = "🥛";

    @ParameterizedTest
    @ValueSource(strings = {"Buy milk", "Buy 2 bottles (1.5 l) @ 5€!", "Buy milk 🥛", "牛奶",
            "👩‍🍳"})
    void acceptsAnyTextInTheTitleAndTheDescription(String text) {
        assertThatCode(() -> TaskValidator.validate(text, text)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   ", "\t", "\n"})
    void rejectsAnEmptyOrWhitespaceOnlyTitleAsBlank(String title) {
        InvalidTaskDetailsException exception = invalid(title, "Get milk");

        assertThat(exception.violations()).containsExactly(new Violation(TITLE, BLANK));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   ", "\t", "\n"})
    void rejectsAnEmptyOrWhitespaceOnlyDescriptionAsBlank(String description) {
        InvalidTaskDetailsException exception = invalid("Buy milk", description);

        assertThat(exception.violations()).containsExactly(new Violation(DESCRIPTION, BLANK));
    }

    @Test
    void acceptsATitleOfExactly100Characters() {
        String title = "a".repeat(100);

        assertThatCode(() -> TaskValidator.validate(title, "Get milk")).doesNotThrowAnyException();
    }

    @Test
    void rejectsATitleOf101CharactersAsTooLong() {
        InvalidTaskDetailsException exception = invalid("a".repeat(101), "Get milk");

        assertThat(exception.violations()).containsExactly(new Violation(TITLE, TOO_LONG));
    }

    @Test
    void acceptsADescriptionOfExactly1000Characters() {
        String description = "a".repeat(1000);

        assertThatCode(() -> TaskValidator.validate("Buy milk", description)).doesNotThrowAnyException();
    }

    @Test
    void rejectsADescriptionOf1001CharactersAsTooLong() {
        InvalidTaskDetailsException exception = invalid("Buy milk", "a".repeat(1001));

        assertThat(exception.violations()).containsExactly(new Violation(DESCRIPTION, TOO_LONG));
    }

    @Test
    void countsAnEmojiAsOneCharacter() {
        String title = EMOJI.repeat(100);
        String description = EMOJI.repeat(1000);

        assertThatCode(() -> TaskValidator.validate(title, description)).doesNotThrowAnyException();
    }

    @Test
    void tellsTheLimitATooLongTitleExceeded() {
        InvalidTaskDetailsException exception = invalid("a".repeat(101), "Get milk");

        assertThat(exception.maxLength(TITLE)).isEqualTo(100);
    }

    @Test
    void tellsTheLimitATooLongDescriptionExceeded() {
        InvalidTaskDetailsException exception = invalid("Buy milk", "a".repeat(1001));

        assertThat(exception.maxLength(DESCRIPTION)).isEqualTo(1000);
    }

    // Line feed, carriage return, tab, null, delete, next line, line and paragraph separators, lone surrogates.
    @ParameterizedTest
    @ValueSource(strings = {"Buy\nmilk", "Buy\rmilk", "Buy\tmilk", "Buy\u0000milk", "Buy\u007Fmilk",
            "Buy\u0085milk", "Buy milk", "Buy milk", "Buy\uD83Emilk", "Buy\uDD5Bmilk"})
    void rejectsLineBreaksControlCharactersAndUnpairedSurrogatesInTheTitle(String title) {
        InvalidTaskDetailsException exception = invalid(title, "Get milk");

        assertThat(exception.violations()).containsExactly(new Violation(TITLE, INVALID_CHARACTERS));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Get\nmilk", "Get\r\nmilk", "Get\tmilk", "Get milk", "Get milk"})
    void acceptsLineBreaksAndTabsInTheDescription(String description) {
        assertThatCode(() -> TaskValidator.validate("Buy milk", description)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(strings = {"Get\u0000milk", "Get\u000Bmilk", "Get\u000Cmilk", "Get\u007Fmilk", "Get\u0085milk",
            "Get\uD83Emilk", "Get\uDD5Bmilk"})
    void rejectsOtherControlCharactersAndUnpairedSurrogatesInTheDescription(String description) {
        InvalidTaskDetailsException exception = invalid("Buy milk", description);

        assertThat(exception.violations()).containsExactly(new Violation(DESCRIPTION, INVALID_CHARACTERS));
    }

    @Test
    void reportsBothProblemsOfAValueThatIsTooLongAndHasInvalidCharacters() {
        InvalidTaskDetailsException exception = invalid("a".repeat(100) + "\nb", "Get milk");

        assertThat(exception.violations())
                .containsExactly(new Violation(TITLE, INVALID_CHARACTERS), new Violation(TITLE, TOO_LONG));
    }

    @Test
    void reportsTheProblemsOfTitleAndDescriptionTogether() {
        InvalidTaskDetailsException exception = invalid("a".repeat(101), " ");

        assertThat(exception.violations())
                .containsExactly(new Violation(TITLE, TOO_LONG), new Violation(DESCRIPTION, BLANK));
    }

    /** Validates values that must be rejected, failing with a readable message if they are accepted. */
    private static InvalidTaskDetailsException invalid(String title, String description) {
        InvalidTaskDetailsException exception = catchThrowableOfType(
                InvalidTaskDetailsException.class, () -> TaskValidator.validate(title, description));
        assertThat(exception)
                .as("title \"%s\" and description \"%s\" should be rejected", title, description)
                .isNotNull();
        return exception;
    }
}
