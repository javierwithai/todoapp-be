package com.javiermediavillavegas.todoapp.domain.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit test of {@link OperationNotAllowedException}: it tells who tried to act on whom. */
class OperationNotAllowedExceptionTest {

    @Test
    void keepsBothUserIds() {
        OperationNotAllowedException exception = new OperationNotAllowedException(7L, 8L);

        assertThat(exception.requestingUserId()).isEqualTo(7L);
        assertThat(exception.userId()).isEqualTo(8L);
    }
}
