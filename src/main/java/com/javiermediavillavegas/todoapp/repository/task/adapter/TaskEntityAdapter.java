package com.javiermediavillavegas.todoapp.repository.task.adapter;

import com.javiermediavillavegas.todoapp.domain.model.NewTask;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.repository.task.entity.TaskEntity;
import java.time.temporal.ChronoUnit;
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

    public Task toModel(TaskEntity entity) {
        return new Task(
                entity.getId(),
                entity.getUserId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getState(),
                entity.getCreationDate(),
                entity.getCompletionDate());
    }
}
