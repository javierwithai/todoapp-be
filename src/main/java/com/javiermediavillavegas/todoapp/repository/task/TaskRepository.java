package com.javiermediavillavegas.todoapp.repository.task;

import com.javiermediavillavegas.todoapp.domain.model.NewTask;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.services.outports.TaskPersistence;
import com.javiermediavillavegas.todoapp.repository.task.adapter.TaskEntityAdapter;
import com.javiermediavillavegas.todoapp.repository.task.entity.TaskEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** Saves and finds tasks in MySQL, implementing the TaskPersistence OUT port. */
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
        return tasks.findById(taskId).map(adapter::toModel);
    }

    @Override
    public List<Task> findByUserId(Long userId) {
        return tasks.findByUserIdOrderByCreationDateAscIdAsc(userId).stream().map(adapter::toModel).toList();
    }

    @Override
    public void lock(Long taskId) {
        // TODO(2026-12-09, Javier) TODO_APP-50: implemented in Repositories
        throw new UnsupportedOperationException();
    }

    @Override
    public Task update(Task task) {
        TaskEntity entity = tasks.findById(task.id()).orElseThrow();
        adapter.copyStateChange(task, entity);
        return adapter.toModel(tasks.save(entity));
    }
}
