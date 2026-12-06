package com.javiermediavillavegas.todoapp.domain.services;

import com.javiermediavillavegas.todoapp.domain.authorization.UserAuthorization;
import com.javiermediavillavegas.todoapp.domain.model.NewTask;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.services.inports.CreateTask;
import com.javiermediavillavegas.todoapp.domain.services.inports.EnsureUserExists;
import com.javiermediavillavegas.todoapp.domain.services.outports.TaskPersistence;
import com.javiermediavillavegas.todoapp.domain.validators.TaskValidator;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creates a task: checks that users create it for themselves, trims and validates the title and description
 * (TaskValidator), checks that the user exists, and saves the new task with its creation time. The transaction boundary
 * is here (ARCHITECTURE.md, SERVICES).
 */
@Service
@Transactional
public class CreateTaskService implements CreateTask {

    private final UserAuthorization userAuthorization;
    private final EnsureUserExists ensureUserExists;
    private final TaskPersistence taskPersistence;
    private final Clock clock;

    public CreateTaskService(
            UserAuthorization userAuthorization,
            EnsureUserExists ensureUserExists,
            TaskPersistence taskPersistence,
            Clock clock) {
        this.userAuthorization = Objects.requireNonNull(userAuthorization);
        this.ensureUserExists = Objects.requireNonNull(ensureUserExists);
        this.taskPersistence = Objects.requireNonNull(taskPersistence);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public Task create(Input input) {
        Objects.requireNonNull(input);
        userAuthorization.requireSameUser(input.requestingUserId(), input.userId());
        // strip() removes Unicode whitespace too, the same whitespace the validator treats as blank.
        String title = input.title().strip();
        String description = input.description().strip();
        TaskValidator.validate(title, description);
        // The only check that reads the database, so it goes last: a request refused before costs it nothing.
        ensureUserExists.ensureExists(input.userId());
        return taskPersistence.save(new NewTask(input.userId(), title, description, Instant.now(clock)));
    }
}
