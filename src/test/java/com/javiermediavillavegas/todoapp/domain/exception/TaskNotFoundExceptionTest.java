package com.javiermediavillavegas.todoapp.domain.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit test of {@link TaskNotFoundException}: it tells which task was not found. */
class TaskNotFoundExceptionTest {

    @Test
    void keepsTheTaskId() {
        TaskNotFoundException exception = new TaskNotFoundException(404L);

        assertThat(exception.taskId()).isEqualTo(404L);
    }

    @Test
    void tellsWhichTaskDoesNotExist() {
        TaskNotFoundException exception = new TaskNotFoundException(404L);

        assertThat(exception).hasMessage("Task 404 does not exist");
    }
}
