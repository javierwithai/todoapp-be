package com.javiermediavillavegas.todoapp.controller.validator;

import com.javiermediavillavegas.todoapp.controller.dto.RegisterUserRequest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

/** Unit test of {@link RegisterUserRequestValidator}: it only checks that name and surname are present. */
class RegisterUserRequestValidatorTest {

    private final RegisterUserRequestValidator validator = new RegisterUserRequestValidator();

    @Test
    void acceptsARequestWithNameAndSurname() {
        assertThatCode(() -> validator.validate(new RegisterUserRequest("Ada", "Lovelace")))
                .doesNotThrowAnyException();
    }

    @Test
    void doesNotJudgeTheValuesThemselves() {
        assertThatCode(() -> validator.validate(new RegisterUserRequest("", "Ada 😀")))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsAMissingName() {
        ValidationException exception = invalid(new RegisterUserRequest(null, "Lovelace"));

        assertThat(exception.violations()).containsExactly(
                new FieldViolation("name", FieldViolation.Code.REQUIRED, "Name is required."));
    }

    @Test
    void rejectsAMissingSurname() {
        ValidationException exception = invalid(new RegisterUserRequest("Ada", null));

        assertThat(exception.violations()).containsExactly(
                new FieldViolation("surname", FieldViolation.Code.REQUIRED, "Surname is required."));
    }

    @Test
    void reportsBothMissingFieldsTogether() {
        ValidationException exception = invalid(new RegisterUserRequest(null, null));

        assertThat(exception.violations()).containsExactly(
                new FieldViolation("name", FieldViolation.Code.REQUIRED, "Name is required."),
                new FieldViolation("surname", FieldViolation.Code.REQUIRED, "Surname is required."));
    }

    /** Validates a request that must be rejected, failing with a readable message if it is accepted. */
    private ValidationException invalid(RegisterUserRequest request) {
        ValidationException exception =
                catchThrowableOfType(ValidationException.class, () -> validator.validate(request));
        assertThat(exception).as("%s should be rejected", request).isNotNull();
        return exception;
    }
}
