package com.javiermediavillavegas.todoapp.controller.adapter;

import com.javiermediavillavegas.todoapp.controller.dto.TaskResponse;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import org.springframework.stereotype.Component;

/** Maps a task of the domain to its response, for every operation that answers with a task. */
@Component
public class TaskAdapter {

    public TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.id(),
                task.userId(),
                task.title(),
                task.description(),
                task.state().name(),
                task.creationDate(),
                task.completionDate());
    }
}
