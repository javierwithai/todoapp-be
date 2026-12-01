package com.javiermediavillavegas.todoapp.domain.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit test of {@link UserNotFoundException}: it tells which user was not found. */
class UserNotFoundExceptionTest {

    @Test
    void keepsTheUserId() {
        UserNotFoundException exception = new UserNotFoundException(99L);

        assertThat(exception.userId()).isEqualTo(99L);
    }
}
