package com.javiermediavillavegas.todoapp.repository.task;

import com.javiermediavillavegas.todoapp.domain.model.NewTask;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.services.outports.TaskPersistence;
import com.javiermediavillavegas.todoapp.repository.task.adapter.TaskEntityAdapter;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** Saves tasks in MySQL, implementing the TaskPersistence OUT port. */
@Repository
public class TaskRepository implements TaskPersistence {

    private final TaskJpaRepository tasks;
    private final TaskEntityAdapter adapter;

    public TaskRepository(TaskJpaRepository tasks, TaskEntityAdapter adapter) {
        this.tasks = tasks;
        this.adapter = adapter;
    }

    @Override
    public Task save(NewTask newTask) {
        return adapter.toModel(tasks.save(adapter.toEntity(newTask)));
    }

    @Override
    public Optional<Task> find(Long taskId) {
        // TODO TODO_APP-48: implemented in Repositories
        throw new UnsupportedOperationException();
    }
}
