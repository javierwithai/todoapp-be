package com.javiermediavillavegas.todoapp.domain.model;

import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class TaskTest {

    private static final Instant CREATED = Instant.parse("2026-12-01T09:30:00Z");

    @Test
    void hasNoCompletionDateWhenCreatedWithoutOne() {
        Task task = new Task(1L, 7L, "Buy milk", "Get milk", TaskState.PENDING, CREATED, null);

        Instant completionDate = task.completionDate();

        assertThat(completionDate).isNull();
    }

    @Test
    void rejectsANullId() {
        assertThatNullPointerException().isThrownBy(() -> new Task(
                null, 7L, "Buy milk", "Get milk", TaskState.PENDING, CREATED, null));
    }

    @Test
    void rejectsANullUserId() {
        assertThatNullPointerException().isThrownBy(() -> new Task(
                1L, null, "Buy milk", "Get milk", TaskState.PENDING, CREATED, null));
    }

    @Test
    void rejectsANullTitle() {
        assertThatNullPointerException().isThrownBy(() -> new Task(
                1L, 7L, null, "Get milk", TaskState.PENDING, CREATED, null));
    }

    @Test
    void rejectsANullDescription() {
        assertThatNullPointerException().isThrownBy(() -> new Task(
                1L, 7L, "Buy milk", null, TaskState.PENDING, CREATED, null));
    }

    @Test
    void rejectsANullState() {
        assertThatNullPointerException().isThrownBy(() -> new Task(
                1L, 7L, "Buy milk", "Get milk", null, CREATED, null));
    }

    @Test
    void rejectsANullCreationDate() {
        assertThatNullPointerException().isThrownBy(() -> new Task(
                1L, 7L, "Buy milk", "Get milk", TaskState.PENDING, null, null));
    }
}
