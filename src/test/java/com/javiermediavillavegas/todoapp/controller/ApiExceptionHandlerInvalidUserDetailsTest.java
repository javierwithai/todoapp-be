package com.javiermediavillavegas.todoapp.controller;

import com.javiermediavillavegas.todoapp.controller.validator.FieldViolation;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Violation;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;

import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Property.NAME;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Property.SURNAME;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Reason.BLANK;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Reason.INVALID_CHARACTERS;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Reason.TOO_LONG;
import static org.assertj.core.api.Assertions.assertThat;

/** Unit test (no Spring) of how {@link ApiExceptionHandler} answers {@link InvalidUserDetailsException}. */
class ApiExceptionHandlerInvalidUserDetailsTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void answersAsAFailedValidation() {
        ProblemDetail problem = handle(new Violation(NAME, BLANK));

        assertThat(problem.getStatus()).isEqualTo(400);
        assertThat(problem.getProperties()).containsEntry("code", "VALIDATION_FAILED");
    }

    @Test
    void reportsABlankValueAsRequired() {
        ProblemDetail problem = handle(new Violation(NAME, BLANK));

        assertThat(errors(problem)).containsExactly(
                new FieldViolation("name", FieldViolation.Code.REQUIRED, "Must not be blank."));
    }

    @Test
    void reportsATooLongValueAsTooLong() {
        ProblemDetail problem = handle(new Violation(SURNAME, TOO_LONG));

        assertThat(errors(problem)).containsExactly(
                new FieldViolation("surname", FieldViolation.Code.TOO_LONG, "Must be at most 10 characters."));
    }

    @Test
    void reportsInvalidCharactersAsInvalid() {
        ProblemDetail problem = handle(new Violation(NAME, INVALID_CHARACTERS));

        assertThat(errors(problem)).containsExactly(
                new FieldViolation("name", FieldViolation.Code.INVALID, "Has characters that are not allowed."));
    }

    @Test
    void reportsEveryProblemInOrder() {
        ProblemDetail problem = handle(new Violation(NAME, BLANK), new Violation(SURNAME, TOO_LONG));

        assertThat(errors(problem)).containsExactly(
                new FieldViolation("name", FieldViolation.Code.REQUIRED, "Must not be blank."),
                new FieldViolation("surname", FieldViolation.Code.TOO_LONG, "Must be at most 10 characters."));
    }

    @Test
    void countsAFieldWithTwoProblemsOnceInTheDetail() {
        ProblemDetail problem = handle(new Violation(NAME, INVALID_CHARACTERS), new Violation(NAME, TOO_LONG));

        assertThat(problem.getDetail()).isEqualTo("The request has 1 invalid field.");
        assertThat(errors(problem)).hasSize(2);
    }

    private ProblemDetail handle(Violation... violations) {
        return handler.invalidUserDetails(new InvalidUserDetailsException(List.of(violations), 10));
    }

    // ProblemDetail keeps its extra properties in an untyped map; "errors" holds the List<FieldViolation> the handler
    // put there.
    @SuppressWarnings("unchecked")
    private static List<FieldViolation> errors(ProblemDetail problem) {
        return (List<FieldViolation>) problem.getProperties().get("errors");
    }
}
