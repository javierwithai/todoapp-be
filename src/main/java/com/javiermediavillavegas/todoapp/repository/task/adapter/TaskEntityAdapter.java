package com.javiermediavillavegas.todoapp.repository.task.adapter;

import com.javiermediavillavegas.todoapp.domain.model.NewTask;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.repository.task.entity.TaskEntity;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import org.springframework.stereotype.Component;

/** Maps between the task repository's JPA entity and the domain's task models. */
@Component
public class TaskEntityAdapter {

    /**
     * The creation date is truncated to microseconds, the precision of the creation_date column, so the task returned
     * right after saving equals the same task read back later. A new task is not completed.
     */
    public TaskEntity toEntity(NewTask newTask) {
        return new TaskEntity(
                newTask.userId(),
                newTask.title(),
                newTask.description(),
                newTask.state(),
                newTask.creationDate().truncatedTo(ChronoUnit.MICROS),
                null);
    }

    /**
     * Copies what a state change changes, and nothing else. The completion date is truncated to microseconds, like the
     * creation date.
     */
    public void copyStateChange(Task task, TaskEntity entity) {
        Instant completionDate = task.completionDate() == null
                ? null
                : task.completionDate().truncatedTo(ChronoUnit.MICROS);
        entity.changeState(task.state(), completionDate);
    }

    public Task toModel(TaskEntity entity) {
        Long id = Objects.requireNonNull(entity.getId(), "A saved entity has an id");
        return new Task(
                id,
                entity.getUserId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getState(),
                entity.getCreationDate(),
                entity.getCompletionDate());
    }
}
