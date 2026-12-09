package com.javiermediavillavegas.todoapp.domain.exception;

import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit test of {@link IllegalStateTransitionException}: it tells which task could not go from which state to which. */
class IllegalStateTransitionExceptionTest {

    @Test
    void keepsTheTaskIdAndBothStates() {
        IllegalStateTransitionException exception =
                new IllegalStateTransitionException(12L, TaskState.COMPLETED, TaskState.PENDING);

        assertThat(exception.taskId()).isEqualTo(12L);
        assertThat(exception.from()).isEqualTo(TaskState.COMPLETED);
        assertThat(exception.to()).isEqualTo(TaskState.PENDING);
    }

    @Test
    void tellsWhichTaskCannotGoFromWhichStateToWhich() {
        IllegalStateTransitionException exception =
                new IllegalStateTransitionException(12L, TaskState.COMPLETED, TaskState.PENDING);

        assertThat(exception).hasMessage("Task 12 cannot change from COMPLETED to PENDING");
    }
}
