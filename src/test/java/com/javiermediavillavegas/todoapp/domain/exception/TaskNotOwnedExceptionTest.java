package com.javiermediavillavegas.todoapp.domain.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit test of {@link TaskNotOwnedException}: it tells which task was asked for, and for which user. */
class TaskNotOwnedExceptionTest {

    @Test
    void keepsTheTaskIdAndTheUserId() {
        TaskNotOwnedException exception = new TaskNotOwnedException(12L, 7L);

        assertThat(exception.taskId()).isEqualTo(12L);
        assertThat(exception.userId()).isEqualTo(7L);
    }

    @Test
    void tellsWhichTaskDoesNotBelongToWhichUser() {
        TaskNotOwnedException exception = new TaskNotOwnedException(12L, 7L);

        assertThat(exception).hasMessage("Task 12 does not belong to user 7");
    }
}
