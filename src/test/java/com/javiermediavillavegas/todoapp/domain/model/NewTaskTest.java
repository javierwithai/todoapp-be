package com.javiermediavillavegas.todoapp.domain.model;

import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class NewTaskTest {

    private static final Instant CREATED = Instant.parse("2026-12-01T09:30:00Z");

    @Test
    void isPending() {
        NewTask newTask = new NewTask(7L, "Buy milk", "Get milk", CREATED);

        TaskState state = newTask.state();

        assertThat(state).isEqualTo(TaskState.PENDING);
    }

    @Test
    void rejectsANullUserId() {
        assertThatNullPointerException().isThrownBy(() -> new NewTask(null, "Buy milk", "Get milk", CREATED));
    }

    @Test
    void rejectsANullTitle() {
        assertThatNullPointerException().isThrownBy(() -> new NewTask(7L, null, "Get milk", CREATED));
    }

    @Test
    void rejectsANullDescription() {
        assertThatNullPointerException().isThrownBy(() -> new NewTask(7L, "Buy milk", null, CREATED));
    }

    @Test
    void rejectsANullCreationDate() {
        assertThatNullPointerException().isThrownBy(() -> new NewTask(7L, "Buy milk", "Get milk", null));
    }
}
