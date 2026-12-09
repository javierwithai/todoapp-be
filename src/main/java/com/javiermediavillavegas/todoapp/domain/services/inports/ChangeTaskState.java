package com.javiermediavillavegas.todoapp.domain.services.inports;

import com.javiermediavillavegas.todoapp.domain.exception.IllegalStateTransitionException;
import com.javiermediavillavegas.todoapp.domain.exception.OperationNotAllowedException;
import com.javiermediavillavegas.todoapp.domain.exception.TaskNotFoundException;
import com.javiermediavillavegas.todoapp.domain.exception.TaskNotOwnedException;
import com.javiermediavillavegas.todoapp.domain.exception.UserNotFoundException;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import java.util.Objects;

/** Changes the state of a task of a user. */
public interface ChangeTaskState {

    /**
     * @return the task as it is afterwards; unchanged if it was already in the requested state
     * @throws OperationNotAllowedException    if the requesting user is not the user whose task is changed
     * @throws UserNotFoundException           if the task is not found and the user does not exist
     * @throws TaskNotFoundException           if there is no task with this id
     * @throws TaskNotOwnedException           if the task belongs to another user
     * @throws IllegalStateTransitionException if the task cannot go to the requested state from its current one
     */
    Task change(Input input);

    /**
     * What is supplied when changing the state of a task.
     *
     * @param requestingUserId the user performing the request
     * @param userId           the user whose task is changed
     * @param taskId           the task to change
     * @param state            the state asked for
     */
    record Input(Long requestingUserId, Long userId, Long taskId, TaskState state) {

        public Input {
            Objects.requireNonNull(requestingUserId);
            Objects.requireNonNull(userId);
            Objects.requireNonNull(taskId);
            Objects.requireNonNull(state);
        }
    }
}
