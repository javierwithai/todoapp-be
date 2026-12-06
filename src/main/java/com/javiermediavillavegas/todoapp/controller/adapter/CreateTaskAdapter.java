package com.javiermediavillavegas.todoapp.controller.adapter;

import com.javiermediavillavegas.todoapp.controller.dto.CreateTaskRequest;
import com.javiermediavillavegas.todoapp.controller.dto.CreateTaskResponse;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.services.inports.CreateTask;
import org.springframework.stereotype.Component;

/** Maps between the task creation DTOs and the domain. Values are passed on as the client sent them. */
@Component
public class CreateTaskAdapter {

    /**
     * @param requestingUserId the user performing the request
     * @param userId           the user the task is created for
     * @param request          a request already checked by CreateTaskRequestValidator, so nothing is missing
     */
    public CreateTask.Input toInput(Long requestingUserId, Long userId, CreateTaskRequest request) {
        return new CreateTask.Input(requestingUserId, userId, request.title(), request.description());
    }

    public CreateTaskResponse toResponse(Task task) {
        return new CreateTaskResponse(
                task.id(),
                task.userId(),
                task.title(),
                task.description(),
                task.state().name(),
                task.creationDate(),
                task.completionDate());
    }
}
