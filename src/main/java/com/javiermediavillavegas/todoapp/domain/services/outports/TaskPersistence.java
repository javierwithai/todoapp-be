package com.javiermediavillavegas.todoapp.domain.services.outports;

import com.javiermediavillavegas.todoapp.domain.model.NewTask;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import java.util.List;
import java.util.Optional;

/** Persists new tasks and their state changes, and finds tasks by their id or by their user. */
public interface TaskPersistence {

    Task save(NewTask newTask);

    /** Finds a task by its id, whoever it belongs to. */
    Optional<Task> find(Long taskId);

    /** Finds the tasks of a user, oldest first (by creation date, then by id). Empty if there are none, never null. */
    List<Task> findByUserId(Long userId);

    /**
     * Keeps others from changing the task until the current transaction ends. Does nothing if there is no such task.
     */
    void lock(Long taskId);

    /** Saves the state and the completion date of an existing task, and returns it as saved. */
    Task update(Task task);
}
