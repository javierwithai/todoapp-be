package com.javiermediavillavegas.todoapp.domain.services.inports;

import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import com.javiermediavillavegas.todoapp.domain.services.inports.ChangeTaskState.Input;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Unit test of {@link ChangeTaskState.Input}: it keeps the ids and the state, and rejects a missing one. */
class ChangeTaskStateInputTest {

    @Test
    void keepsTheIdsAndTheState() {
        Input input = new Input(7L, 8L, 12L, TaskState.COMPLETED);

        assertThat(input.requestingUserId()).isEqualTo(7L);
        assertThat(input.userId()).isEqualTo(8L);
        assertThat(input.taskId()).isEqualTo(12L);
        assertThat(input.state()).isEqualTo(TaskState.COMPLETED);
    }

    @Test
    void rejectsANullRequestingUserId() {
        assertThatNullPointerException().isThrownBy(() -> new Input(null, 8L, 12L, TaskState.COMPLETED));
    }

    @Test
    void rejectsANullUserId() {
        assertThatNullPointerException().isThrownBy(() -> new Input(7L, null, 12L, TaskState.COMPLETED));
    }

    @Test
    void rejectsANullTaskId() {
        assertThatNullPointerException().isThrownBy(() -> new Input(7L, 8L, null, TaskState.COMPLETED));
    }

    @Test
    void rejectsANullState() {
        assertThatNullPointerException().isThrownBy(() -> new Input(7L, 8L, 12L, null));
    }
}
