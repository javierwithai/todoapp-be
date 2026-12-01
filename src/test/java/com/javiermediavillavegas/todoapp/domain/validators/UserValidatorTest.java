package com.javiermediavillavegas.todoapp.domain.validators;

import com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Violation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Property.NAME;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Property.SURNAME;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Reason.BLANK;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Reason.INVALID_CHARACTERS;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Reason.TOO_LONG;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

/** Unit test of {@link UserValidator}: the rules about a user's name and surname. */
class UserValidatorTest {

    private static final String TWENTY_FIVE_LETTERS = "abcdefghijklmnopqrstuvwxy";
    private static final String TWENTY_SIX_LETTERS = "abcdefghijklmnopqrstuvwxyz";

    @ParameterizedTest
    @ValueSource(strings = {"Ada", "José", "Zoë", "李", "Jean-Luc", "O'Brien", "D’Arcy", "J. R.", "Ada Augusta"})
    void acceptsLettersOfAnyLanguageSpacesHyphensApostrophesAndPeriods(String name) {
        assertThatCode(() -> UserValidator.validate(name, "Lovelace")).doesNotThrowAnyException();
    }

    @Test
    void acceptsAnAccentWrittenAsALetterPlusACombiningMark() {
        String decomposedJose = "José";

        assertThatCode(() -> UserValidator.validate(decomposedJose, "Lovelace")).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   ", "\t"})
    void rejectsAnEmptyOrWhitespaceOnlyValueAsBlank(String name) {
        InvalidUserDetailsException exception = invalid(name, "Lovelace");

        assertThat(exception.violations()).containsExactly(new Violation(NAME, BLANK));
    }

    @Test
    void acceptsExactly25Characters() {
        assertThatCode(() -> UserValidator.validate(TWENTY_FIVE_LETTERS, TWENTY_FIVE_LETTERS))
                .doesNotThrowAnyException();
    }

    @Test
    void rejects26CharactersAsTooLong() {
        InvalidUserDetailsException exception = invalid(TWENTY_SIX_LETTERS, "Lovelace");

        assertThat(exception.violations()).containsExactly(new Violation(NAME, TOO_LONG));
    }

    @Test
    void tellsTheLimitATooLongValueExceeded() {
        InvalidUserDetailsException exception = invalid(TWENTY_SIX_LETTERS, "Lovelace");

        assertThat(exception.maxLength()).isEqualTo(25);
    }

    @Test
    void countsALetterOutsideTheBasicPlaneAsOneCharacter() {
        // 25 copies of U+20000, a CJK letter written with two UTF-16 units: 25 characters, String.length() 50.
        String twentyFiveRareLetters = "𠀀".repeat(25);

        assertThatCode(() -> UserValidator.validate(twentyFiveRareLetters, "Lovelace")).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(strings = {"Ada 😀", "Ada❤", "Ada2", "Ada!", "Ada_", "Ada@home"})
    void rejectsEmojisDigitsAndOtherSymbols(String name) {
        InvalidUserDetailsException exception = invalid(name, "Lovelace");

        assertThat(exception.violations()).containsExactly(new Violation(NAME, INVALID_CHARACTERS));
    }

    @Test
    void reportsBothProblemsOfAValueThatIsTooLongAndHasInvalidCharacters() {
        InvalidUserDetailsException exception = invalid("abcdefghijklmnopqrstuvwxy1", "Lovelace");

        assertThat(exception.violations())
                .containsExactly(new Violation(NAME, INVALID_CHARACTERS), new Violation(NAME, TOO_LONG));
    }

    @Test
    void reportsTheProblemsOfNameAndSurnameTogether() {
        InvalidUserDetailsException exception = invalid(" ", TWENTY_SIX_LETTERS);

        assertThat(exception.violations())
                .containsExactly(new Violation(NAME, BLANK), new Violation(SURNAME, TOO_LONG));
    }

    /** Validates values that must be rejected, failing with a readable message if they are accepted. */
    private static InvalidUserDetailsException invalid(String name, String surname) {
        InvalidUserDetailsException exception =
                catchThrowableOfType(InvalidUserDetailsException.class, () -> UserValidator.validate(name, surname));
        assertThat(exception)
                .as("name \"%s\" and surname \"%s\" should be rejected", name, surname)
                .isNotNull();
        return exception;
    }
}
