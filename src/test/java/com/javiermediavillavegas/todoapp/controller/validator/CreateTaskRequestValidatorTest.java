package com.javiermediavillavegas.todoapp.controller.validator;

import com.javiermediavillavegas.todoapp.controller.dto.CreateTaskRequest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

/** Unit test of {@link CreateTaskRequestValidator}: it only checks that title and description are present. */
class CreateTaskRequestValidatorTest {

    private final CreateTaskRequestValidator validator = new CreateTaskRequestValidator();

    @Test
    void acceptsARequestWithTitleAndDescription() {
        assertThatCode(() -> validator.validate(new CreateTaskRequest("Buy milk", "Get milk")))
                .doesNotThrowAnyException();
    }

    @Test
    void doesNotJudgeTheValuesThemselves() {
        assertThatCode(() -> validator.validate(new CreateTaskRequest("", "  \n")))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsAMissingTitle() {
        ValidationException exception = invalid(new CreateTaskRequest(null, "Get milk"));

        assertThat(exception.violations()).containsExactly(
                new FieldViolation("title", FieldViolation.Code.REQUIRED, "Title is required."));
    }

    @Test
    void rejectsAMissingDescription() {
        ValidationException exception = invalid(new CreateTaskRequest("Buy milk", null));

        assertThat(exception.violations()).containsExactly(
                new FieldViolation("description", FieldViolation.Code.REQUIRED, "Description is required."));
    }

    @Test
    void reportsBothMissingFieldsTogether() {
        ValidationException exception = invalid(new CreateTaskRequest(null, null));

        assertThat(exception.violations()).containsExactly(
                new FieldViolation("title", FieldViolation.Code.REQUIRED, "Title is required."),
                new FieldViolation("description", FieldViolation.Code.REQUIRED, "Description is required."));
    }

    /** Validates a request that must be rejected, failing with a readable message if it is accepted. */
    private ValidationException invalid(CreateTaskRequest request) {
        ValidationException exception =
                catchThrowableOfType(ValidationException.class, () -> validator.validate(request));
        assertThat(exception).as("%s should be rejected", request).isNotNull();
        return exception;
    }
}
