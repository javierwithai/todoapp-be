package com.javiermediavillavegas.todoapp.domain.services;

import com.javiermediavillavegas.todoapp.domain.authorization.UserAuthorization;
import com.javiermediavillavegas.todoapp.domain.exception.TaskNotFoundException;
import com.javiermediavillavegas.todoapp.domain.exception.TaskNotOwnedException;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.services.inports.EnsureUserExists;
import com.javiermediavillavegas.todoapp.domain.services.inports.RetrieveTask;
import com.javiermediavillavegas.todoapp.domain.services.outports.TaskPersistence;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Retrieves a task of a user: checks that users retrieve their own tasks, and finds the task. The transaction boundary
 * is here (ARCHITECTURE.md, SERVICES).
 */
@Service
@Transactional(readOnly = true)
public class RetrieveTaskService implements RetrieveTask {

    private final UserAuthorization userAuthorization;
    private final EnsureUserExists ensureUserExists;
    private final TaskPersistence taskPersistence;

    public RetrieveTaskService(
            UserAuthorization userAuthorization,
            EnsureUserExists ensureUserExists,
            TaskPersistence taskPersistence) {
        this.userAuthorization = Objects.requireNonNull(userAuthorization);
        this.ensureUserExists = Objects.requireNonNull(ensureUserExists);
        this.taskPersistence = Objects.requireNonNull(taskPersistence);
    }

    @Override
    public Task retrieve(Input input) {
        Objects.requireNonNull(input);
        userAuthorization.requireSameUser(input.requestingUserId(), input.userId());
        Optional<Task> found = taskPersistence.find(input.taskId());
        if (found.isPresent() && found.get().userId().equals(input.userId())) {
            return found.get();
        }
        // The spec checks that the user exists before looking for the task. Here the task is picked up first and the
        // user is checked only on a miss, so the common case costs one query. The responses are the same: a missing
        // user is still reported before either task error.
        ensureUserExists.ensureExists(input.userId());
        throw found
                .<RuntimeException>map(task -> new TaskNotOwnedException(task.id(), input.userId()))
                .orElseGet(() -> new TaskNotFoundException(input.taskId()));
    }
}
