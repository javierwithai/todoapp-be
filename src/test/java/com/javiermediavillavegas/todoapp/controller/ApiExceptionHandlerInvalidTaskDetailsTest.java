package com.javiermediavillavegas.todoapp.controller;

import com.javiermediavillavegas.todoapp.controller.validator.FieldViolation;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Violation;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;

import static com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Property.DESCRIPTION;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Property.TITLE;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Reason.BLANK;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Reason.INVALID_CHARACTERS;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Reason.TOO_LONG;
import static org.assertj.core.api.Assertions.assertThat;

/** Unit test (no Spring) of how {@link ApiExceptionHandler} answers {@link InvalidTaskDetailsException}. */
class ApiExceptionHandlerInvalidTaskDetailsTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void answersAsAFailedValidation() {
        ProblemDetail problem = handle(new Violation(TITLE, BLANK));

        assertThat(problem.getStatus()).isEqualTo(400);
        assertThat(problem.getProperties()).containsEntry("code", "VALIDATION_FAILED");
    }

    @Test
    void reportsABlankValueAsRequired() {
        ProblemDetail problem = handle(new Violation(TITLE, BLANK));

        assertThat(errors(problem)).containsExactly(
                new FieldViolation("title", FieldViolation.Code.REQUIRED, "Must not be blank."));
    }

    @Test
    void reportsATooLongTitleWithTheTitleLimit() {
        ProblemDetail problem = handle(new Violation(TITLE, TOO_LONG));

        assertThat(errors(problem)).containsExactly(
                new FieldViolation("title", FieldViolation.Code.TOO_LONG, "Must be at most 10 characters."));
    }

    @Test
    void reportsATooLongDescriptionWithTheDescriptionLimit() {
        ProblemDetail problem = handle(new Violation(DESCRIPTION, TOO_LONG));

        assertThat(errors(problem)).containsExactly(
                new FieldViolation("description", FieldViolation.Code.TOO_LONG, "Must be at most 20 characters."));
    }

    @Test
    void reportsInvalidCharactersAsInvalid() {
        ProblemDetail problem = handle(new Violation(DESCRIPTION, INVALID_CHARACTERS));

        assertThat(errors(problem)).containsExactly(
                new FieldViolation("description", FieldViolation.Code.INVALID, "Has characters that are not allowed."));
    }

    @Test
    void reportsEveryProblemInOrder() {
        ProblemDetail problem = handle(new Violation(TITLE, BLANK), new Violation(DESCRIPTION, INVALID_CHARACTERS));

        assertThat(errors(problem)).containsExactly(
                new FieldViolation("title", FieldViolation.Code.REQUIRED, "Must not be blank."),
                new FieldViolation("description", FieldViolation.Code.INVALID, "Has characters that are not allowed."));
    }

    @Test
    void countsAFieldWithTwoProblemsOnceInTheDetail() {
        ProblemDetail problem = handle(new Violation(TITLE, INVALID_CHARACTERS), new Violation(TITLE, TOO_LONG));

        assertThat(problem.getDetail()).isEqualTo("The request has 1 invalid field.");
        assertThat(errors(problem)).hasSize(2);
    }

    private ProblemDetail handle(Violation... violations) {
        return handler.invalidTaskDetails(new InvalidTaskDetailsException(List.of(violations), 10, 20));
    }

    // ProblemDetail keeps its extra properties in an untyped map; "errors" holds the List<FieldViolation> the handler
    // put there.
    @SuppressWarnings("unchecked")
    private static List<FieldViolation> errors(ProblemDetail problem) {
        return (List<FieldViolation>) problem.getProperties().get("errors");
    }
}
