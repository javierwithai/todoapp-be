package com.javiermediavillavegas.todoapp.domain.services.inports;

import com.javiermediavillavegas.todoapp.domain.exception.OperationNotAllowedException;
import com.javiermediavillavegas.todoapp.domain.exception.UserNotFoundException;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import java.util.List;
import java.util.Objects;

/** Lists the tasks of a user, whatever their state, oldest first. It changes nothing. */
public interface ListTasks {

    /**
     * @return the tasks of the user ordered by creation date, oldest first; empty if the user has none, never null
     * @throws OperationNotAllowedException if the requesting user is not the user whose tasks are asked for
     * @throws UserNotFoundException        if the user has no tasks and does not exist
     */
    List<Task> list(Input input);

    /**
     * What is supplied when listing tasks.
     *
     * @param requestingUserId the user performing the request
     * @param userId           the user whose tasks are asked for
     */
    record Input(Long requestingUserId, Long userId) {

        public Input {
            Objects.requireNonNull(requestingUserId);
            Objects.requireNonNull(userId);
        }
    }
}
