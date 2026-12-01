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

        assertThatThrownBy(() -> new InvalidUserDetailsException(noViolations))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid user details need at least one violation");
    }

    @Test
    void keepsTheViolationsItWasGiven() {
        Violation blankName = new Violation(NAME, BLANK);

        InvalidUserDetailsException exception = new InvalidUserDetailsException(List.of(blankName));

        assertThat(exception.violations()).containsExactly(blankName);
    }
}
