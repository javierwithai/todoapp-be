package com.javiermediavillavegas.todoapp.domain.services.inports;

import com.javiermediavillavegas.todoapp.domain.model.Task;
import java.util.Objects;

/** Creates a task for a user. */
public interface CreateTask {

    Task create(Input input);

    /**
     * What is supplied when creating a task. The title and description are as received: the service trims and validates
     * them.
     *
     * @param requestingUserId the user performing the request
     * @param userId           the user the task is created for
     */
    record Input(Long requestingUserId, Long userId, String title, String description) {

        public Input {
            Objects.requireNonNull(requestingUserId);
            Objects.requireNonNull(userId);
            Objects.requireNonNull(title);
            Objects.requireNonNull(description);
        }
    }
}
