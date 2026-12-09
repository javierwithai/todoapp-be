package com.javiermediavillavegas.todoapp.controller.adapter;

import com.javiermediavillavegas.todoapp.controller.dto.ChangeTaskStateRequest;
import com.javiermediavillavegas.todoapp.controller.dto.CreateTaskRequest;
import com.javiermediavillavegas.todoapp.controller.dto.TaskResponse;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.services.inports.ChangeTaskState;
import com.javiermediavillavegas.todoapp.domain.services.inports.CreateTask;
import com.javiermediavillavegas.todoapp.domain.services.inports.ListTasks;
import com.javiermediavillavegas.todoapp.domain.services.inports.RetrieveTask;
import org.springframework.stereotype.Component;

/**
 * Maps what the client asks about tasks to the domain, and the tasks of the domain to their responses. Ids and values
 * are passed on as the client sent them.
 */
@Component
public class TaskAdapter {

    /**
     * @param requestingUserId the user performing the request
     * @param userId           the user the task is created for
     * @param request          a request already checked by CreateTaskRequestValidator, so nothing is missing
     */
    public CreateTask.Input toCreateInput(Long requestingUserId, Long userId, CreateTaskRequest request) {
        return new CreateTask.Input(requestingUserId, userId, request.title(), request.description());
    }

    /**
     * @param requestingUserId the user performing the request
     * @param userId           the user whose tasks are asked for
     * @param taskId           the task to retrieve
     */
    public RetrieveTask.Input toRetrieveInput(Long requestingUserId, Long userId, Long taskId) {
        return new RetrieveTask.Input(requestingUserId, userId, taskId);
    }

    /**
     * @param requestingUserId the user performing the request
     * @param userId           the user whose tasks are asked for
     */
    public ListTasks.Input toListInput(Long requestingUserId, Long userId) {
        return new ListTasks.Input(requestingUserId, userId);
    }

    /**
     * @param requestingUserId the user performing the request
     * @param userId           the user whose task is changed
     * @param taskId           the task to change
     * @param request          a request already checked by ChangeTaskStateRequestValidator, so nothing is missing
     */
    public ChangeTaskState.Input toChangeStateInput(
            Long requestingUserId, Long userId, Long taskId, ChangeTaskStateRequest request) {
        return new ChangeTaskState.Input(requestingUserId, userId, taskId, request.state());
    }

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
