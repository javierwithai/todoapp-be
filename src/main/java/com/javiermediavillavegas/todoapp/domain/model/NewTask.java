package com.javiermediavillavegas.todoapp.domain.model;

import java.time.Instant;
import java.util.Objects;

/**
 * A task to be created, before persistence assigns its id. Its values are validated by the service before it is
 * created: the model itself holds no validation logic.
 */
public record NewTask(Long userId, String title, String description, Instant creationDate) {

    public NewTask {
        Objects.requireNonNull(userId);
        Objects.requireNonNull(title);
        Objects.requireNonNull(description);
        Objects.requireNonNull(creationDate);
    }

    /** Every new task is pending. It is not a component, so no new task can be created in another state. */
    public TaskState state() {
        return TaskState.PENDING;
    }
}
