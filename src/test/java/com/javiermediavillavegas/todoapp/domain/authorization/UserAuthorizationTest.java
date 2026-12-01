package com.javiermediavillavegas.todoapp.domain.authorization;

import com.javiermediavillavegas.todoapp.domain.exception.OperationNotAllowedException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test of {@link UserAuthorization}: users may only act on themselves. */
class UserAuthorizationTest {

    private final UserAuthorization authorization = new UserAuthorization();

    @Test
    void allowsTheSameUser() {
        // Beyond Java's cache of small Long values, so equal ids are two different objects.
        Long requestingUserId = Long.valueOf("1000");
        Long userId = Long.valueOf("1000");

        assertThatCode(() -> authorization.requireSameUser(requestingUserId, userId)).doesNotThrowAnyException();
    }

    @Test
    void refusesADifferentUser() {
        assertThatThrownBy(() -> authorization.requireSameUser(7L, 8L))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("User 7 is not allowed to perform this operation for user 8");
    }

    @Test
    void rejectsANullRequestingUserId() {
        assertThatNullPointerException().isThrownBy(() -> authorization.requireSameUser(null, 8L));
    }

    @Test
    void rejectsANullUserId() {
        assertThatNullPointerException().isThrownBy(() -> authorization.requireSameUser(7L, null));
    }
}
