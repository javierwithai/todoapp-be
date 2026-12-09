package com.javiermediavillavegas.todoapp.domain.services;

import com.javiermediavillavegas.todoapp.domain.authorization.UserAuthorization;
import com.javiermediavillavegas.todoapp.domain.exception.IllegalStateTransitionException;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.services.inports.ChangeTaskState;
import com.javiermediavillavegas.todoapp.domain.services.inports.RetrieveTask;
import com.javiermediavillavegas.todoapp.domain.services.outports.TaskPersistence;
import java.time.Clock;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Changes the state of a task of a user: decides whether the change is allowed and saves it. The transaction boundary
 * is here (ARCHITECTURE.md, SERVICES).
 */
@Service
@Transactional
public class ChangeTaskStateService implements ChangeTaskState {

    private final UserAuthorization userAuthorization;
    private final TaskPersistence taskPersistence;
    private final RetrieveTask retrieveTask;
    private final Clock clock;

    public ChangeTaskStateService(
            UserAuthorization userAuthorization,
            TaskPersistence taskPersistence,
            RetrieveTask retrieveTask,
            Clock clock) {
        this.userAuthorization = Objects.requireNonNull(userAuthorization);
        this.taskPersistence = Objects.requireNonNull(taskPersistence);
        this.retrieveTask = Objects.requireNonNull(retrieveTask);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public Task change(Input input) {
        Objects.requireNonNull(input);
        // Also checked when retrieving, but a refused request must not reach the database to lock anything.
        userAuthorization.requireSameUser(input.requestingUserId(), input.userId());
        // Locked before it is read, so that a simultaneous change waits and then sees the new state.
        taskPersistence.lock(input.taskId());
        Task task = retrieveTask.retrieve(
                new RetrieveTask.Input(input.requestingUserId(), input.userId(), input.taskId()));
        if (task.state() == input.state()) {
            return task;
        }
        Task changed = switch (input.state()) {
            case IN_PROGRESS -> task.start();
            case COMPLETED -> task.complete(clock.instant());
            case PENDING -> throw new IllegalStateTransitionException(task.id(), task.state(), input.state());
        };
        return taskPersistence.update(changed);
    }
}
