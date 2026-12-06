package com.javiermediavillavegas.todoapp.domain.services.outports;

import com.javiermediavillavegas.todoapp.domain.model.NewTask;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import java.util.Optional;

/** Persists a new task and returns it with its assigned id, and finds a task by its id. */
public interface TaskPersistence {

    Task save(NewTask newTask);

    /** Finds a task by its id, whoever it belongs to. */
    Optional<Task> find(Long taskId);
}
