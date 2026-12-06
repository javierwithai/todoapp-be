package com.javiermediavillavegas.todoapp.domain.services.inports;

import com.javiermediavillavegas.todoapp.domain.services.inports.RetrieveTask.Input;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Unit test of {@link RetrieveTask.Input}: it keeps the three ids and rejects a missing one. */
class RetrieveTaskInputTest {

    @Test
    void keepsTheRequestingUserIdTheUserIdAndTheTaskId() {
        Input input = new Input(7L, 8L, 12L);

        assertThat(input.requestingUserId()).isEqualTo(7L);
        assertThat(input.userId()).isEqualTo(8L);
        assertThat(input.taskId()).isEqualTo(12L);
    }

    @Test
    void rejectsANullRequestingUserId() {
        assertThatNullPointerException().isThrownBy(() -> new Input(null, 8L, 12L));
    }

    @Test
    void rejectsANullUserId() {
        assertThatNullPointerException().isThrownBy(() -> new Input(7L, null, 12L));
    }

    @Test
    void rejectsANullTaskId() {
        assertThatNullPointerException().isThrownBy(() -> new Input(7L, 8L, null));
    }
}
