package com.javiermediavillavegas.todoapp.domain.model;

import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class TaskStateChangesTest {

    private static final Instant CREATED = Instant.parse("2026-12-01T09:30:00Z");
    private static final Instant COMPLETED = Instant.parse("2026-12-09T10:00:00Z");

    @Test
    void startsAPendingTask() {
        Task task = task(TaskState.PENDING, null);

        Task started = task.start();

        assertThat(started).isEqualTo(task(TaskState.IN_PROGRESS, null));
    }

    @Test
    void reopensACompletedTaskRemovingItsCompletionDate() {
        Task task = task(TaskState.COMPLETED, COMPLETED);

        Task reopened = task.start();

        assertThat(reopened).isEqualTo(task(TaskState.IN_PROGRESS, null));
    }

    @Test
    void completesAPendingTaskAtTheGivenMoment() {
        Task task = task(TaskState.PENDING, null);

        Task completed = task.complete(COMPLETED);

        assertThat(completed).isEqualTo(task(TaskState.COMPLETED, COMPLETED));
    }

    @Test
    void completesATaskInProgressAtTheGivenMoment() {
        Task task = task(TaskState.IN_PROGRESS, null);

        Task completed = task.complete(COMPLETED);

        assertThat(completed).isEqualTo(task(TaskState.COMPLETED, COMPLETED));
    }

    @Test
    void startingATaskInProgressHasNoEffect() {
        Task task = task(TaskState.IN_PROGRESS, null);

        Task started = task.start();

        assertThat(started).isEqualTo(task(TaskState.IN_PROGRESS, null));
    }

    @Test
    void completingACompletedTaskKeepsItsCompletionDate() {
        Task task = task(TaskState.COMPLETED, COMPLETED);

        Task completed = task.complete(Instant.parse("2026-12-10T08:00:00Z"));

        assertThat(completed).isEqualTo(task(TaskState.COMPLETED, COMPLETED));
    }

    @Test
    void refusesToCompleteATaskWithoutAMoment() {
        Task task = task(TaskState.PENDING, null);

        assertThatNullPointerException().isThrownBy(() -> task.complete(null));
    }

    private static Task task(TaskState state, Instant completionDate) {
        return new Task(12L, 7L, "Buy milk", "Get milk", state, CREATED, completionDate);
    }
}
