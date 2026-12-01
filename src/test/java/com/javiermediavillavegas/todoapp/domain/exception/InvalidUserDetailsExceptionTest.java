package com.javiermediavillavegas.todoapp.domain.exception;

import com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Violation;
import java.util.List;
import org.junit.jupiter.api.Test;

import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Property.NAME;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Reason.BLANK;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test of {@link InvalidUserDetailsException}: it always reports at least one problem. */
class InvalidUserDetailsExceptionTest {

    @Test
    void rejectsAnEmptyListOfViolations() {
        List<Violation> noViolations = List.of();

        assertThatThrownBy(() -> new InvalidUserDetailsException(noViolations, 25))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid user details need at least one violation");
    }

    @Test
    void keepsTheViolationsAndTheLimitItWasGiven() {
        Violation blankName = new Violation(NAME, BLANK);

        InvalidUserDetailsException exception = new InvalidUserDetailsException(List.of(blankName), 25);

        assertThat(exception.violations()).containsExactly(blankName);
        assertThat(exception.maxLength()).isEqualTo(25);
    }
}
