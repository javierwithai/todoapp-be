package com.javiermediavillavegas.todoapp.domain.model;

import java.time.Instant;
import java.util.Objects;

/**
 * A persisted task of a user.
 *
 * @param completionDate when the task was completed. Null unless the state is COMPLETED: the service operations keep
 *                       that true, the model does not check it
 */
public record Task(
        Long id,
        Long userId,
        String title,
        String description,
        TaskState state,
        Instant creationDate,
        Instant completionDate) {

    public Task {
        Objects.requireNonNull(id);
        Objects.requireNonNull(userId);
        Objects.requireNonNull(title);
        Objects.requireNonNull(description);
        Objects.requireNonNull(state);
        Objects.requireNonNull(creationDate);
    }

    /** This task in progress, with no completion date, also when reopening a completed one. */
    public Task start() {
        return in(TaskState.IN_PROGRESS, null);
    }

    /** This task completed at the given moment. A completed task is returned as it is, keeping its completion date. */
    public Task complete(Instant now) {
        Objects.requireNonNull(now);
        return state == TaskState.COMPLETED ? this : in(TaskState.COMPLETED, now);
    }

    private Task in(TaskState newState, Instant newCompletionDate) {
        return new Task(id, userId, title, description, newState, creationDate, newCompletionDate);
    }
}
