package com.javiermediavillavegas.todoapp.domain.services;

import com.javiermediavillavegas.todoapp.domain.authorization.UserAuthorization;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.services.inports.EnsureUserExists;
import com.javiermediavillavegas.todoapp.domain.services.inports.ListTasks;
import com.javiermediavillavegas.todoapp.domain.services.outports.TaskPersistence;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lists the tasks of a user: checks that users list their own tasks, and finds the tasks. The transaction boundary is
 * here (ARCHITECTURE.md, SERVICES).
 */
@Service
@Transactional(readOnly = true)
public class ListTasksService implements ListTasks {

    private final UserAuthorization userAuthorization;
    private final EnsureUserExists ensureUserExists;
    private final TaskPersistence taskPersistence;

    public ListTasksService(
            UserAuthorization userAuthorization,
            EnsureUserExists ensureUserExists,
            TaskPersistence taskPersistence) {
        this.userAuthorization = Objects.requireNonNull(userAuthorization);
        this.ensureUserExists = Objects.requireNonNull(ensureUserExists);
        this.taskPersistence = Objects.requireNonNull(taskPersistence);
    }

    @Override
    public List<Task> list(Input input) {
        Objects.requireNonNull(input);
        userAuthorization.requireSameUser(input.requestingUserId(), input.userId());
        List<Task> tasks = taskPersistence.findByUserId(input.userId());
        if (tasks.isEmpty()) {
            // The spec checks that the user exists before looking for the tasks. Here the tasks are picked up first
            // and the user is checked only when there are none, so the common case costs one query. The responses are
            // the same: a user with tasks must exist (foreign key), so a missing user has none.
            ensureUserExists.ensureExists(input.userId());
        }
        return tasks;
    }
}
