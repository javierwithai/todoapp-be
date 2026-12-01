package com.javiermediavillavegas.todoapp.domain.services.outports;

import com.javiermediavillavegas.todoapp.domain.model.NewTask;
import com.javiermediavillavegas.todoapp.domain.model.Task;

/** Persists a new task and returns it with its assigned id. */
public interface TaskPersistence {

    Task save(NewTask newTask);
}
