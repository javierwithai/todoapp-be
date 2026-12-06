package com.javiermediavillavegas.todoapp.domain.services.inports;

import com.javiermediavillavegas.todoapp.domain.exception.OperationNotAllowedException;
import com.javiermediavillavegas.todoapp.domain.exception.TaskNotFoundException;
import com.javiermediavillavegas.todoapp.domain.exception.TaskNotOwnedException;
import com.javiermediavillavegas.todoapp.domain.exception.UserNotFoundException;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import java.util.Objects;

/** Retrieves a task of a user, whatever its state. It changes nothing. */
public interface RetrieveTask {

    /**
     * @throws OperationNotAllowedException if the requesting user is not the user whose tasks are asked for
     * @throws UserNotFoundException        if the task is not found and a user does not exist
     * @throws TaskNotFoundException        if there is no task with this id
     * @throws TaskNotOwnedException        if the task belongs to another user
     */
    Task retrieve(Input input);

    /**
     * What is supplied when retrieving a task.
     *
     * @param requestingUserId the user performing the request
     * @param userId           the user whose tasks are asked for
     * @param taskId           the task to retrieve
     */
    record Input(Long requestingUserId, Long userId, Long taskId) {

        public Input {
            Objects.requireNonNull(requestingUserId);
            Objects.requireNonNull(userId);
            Objects.requireNonNull(taskId);
        }
    }
}
