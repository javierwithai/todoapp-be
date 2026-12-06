package com.javiermediavillavegas.todoapp.domain.exception;

import com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Violation;
import java.util.List;
import org.junit.jupiter.api.Test;

import static com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Property.DESCRIPTION;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Property.TITLE;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Reason.BLANK;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test of {@link InvalidTaskDetailsException}: it always reports at least one problem. */
class InvalidTaskDetailsExceptionTest {

    @Test
    void rejectsAnEmptyListOfViolations() {
        List<Violation> noViolations = List.of();

        assertThatThrownBy(() -> new InvalidTaskDetailsException(noViolations, 100, 1000))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid task details need at least one violation");
    }

    @Test
    void keepsTheViolationsItWasGiven() {
        Violation blankTitle = new Violation(TITLE, BLANK);

        InvalidTaskDetailsException exception = new InvalidTaskDetailsException(List.of(blankTitle), 100, 1000);

        assertThat(exception.violations()).containsExactly(blankTitle);
    }

    @Test
    void tellsTheLimitOfTheTitle() {
        InvalidTaskDetailsException exception =
                new InvalidTaskDetailsException(List.of(new Violation(TITLE, BLANK)), 100, 1000);

        int maxLength = exception.maxLength(TITLE);

        assertThat(maxLength).isEqualTo(100);
    }

    @Test
    void tellsTheLimitOfTheDescription() {
        InvalidTaskDetailsException exception =
                new InvalidTaskDetailsException(List.of(new Violation(DESCRIPTION, BLANK)), 100, 1000);

        int maxLength = exception.maxLength(DESCRIPTION);

        assertThat(maxLength).isEqualTo(1000);
    }
}
