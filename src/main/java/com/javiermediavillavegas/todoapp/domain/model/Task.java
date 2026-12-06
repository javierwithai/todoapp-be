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
}
