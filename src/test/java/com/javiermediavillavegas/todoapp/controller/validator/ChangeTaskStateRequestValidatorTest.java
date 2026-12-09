package com.javiermediavillavegas.todoapp.controller.validator;

import com.javiermediavillavegas.todoapp.controller.dto.ChangeTaskStateRequest;
import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

/** Unit test of {@link ChangeTaskStateRequestValidator}: it only checks that the state is present. */
class ChangeTaskStateRequestValidatorTest {

    private final ChangeTaskStateRequestValidator validator = new ChangeTaskStateRequestValidator();

    @Test
    void acceptsARequestWithAState() {
        ChangeTaskStateRequest request = new ChangeTaskStateRequest(TaskState.COMPLETED);

        assertThatCode(() -> validator.validate(request)).doesNotThrowAnyException();
    }

    @Test
    void rejectsAMissingState() {
        ChangeTaskStateRequest request = new ChangeTaskStateRequest(null);

        ValidationException exception =
                catchThrowableOfType(ValidationException.class, () -> validator.validate(request));

        assertThat(exception).isNotNull();
        assertThat(exception.violations()).containsExactly(
                new FieldViolation("state", FieldViolation.Code.REQUIRED, "State is required."));
    }
}
