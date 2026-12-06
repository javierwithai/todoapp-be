package com.javiermediavillavegas.todoapp.domain.services.inports;

import com.javiermediavillavegas.todoapp.domain.services.inports.ListTasks.Input;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Unit test of {@link ListTasks.Input}: it keeps the two ids and rejects a missing one. */
class ListTasksInputTest {

    @Test
    void keepsTheRequestingUserIdAndTheUserId() {
        Input input = new Input(7L, 8L);

        assertThat(input.requestingUserId()).isEqualTo(7L);
        assertThat(input.userId()).isEqualTo(8L);
    }

    @Test
    void rejectsANullRequestingUserId() {
        assertThatNullPointerException().isThrownBy(() -> new Input(null, 8L));
    }

    @Test
    void rejectsANullUserId() {
        assertThatNullPointerException().isThrownBy(() -> new Input(7L, null));
    }
}
