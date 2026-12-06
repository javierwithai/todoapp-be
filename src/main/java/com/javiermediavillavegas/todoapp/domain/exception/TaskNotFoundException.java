package com.javiermediavillavegas.todoapp.domain.exception;

/**
 * Thrown when there is no task with the given id. It carries no HTTP information: the controller's exception handler
 * turns it into a response.
 */
// Exceptions are Serializable only because Throwable is. The app never uses Java serialization, so a
// serialVersionUID would protect nothing.
@SuppressWarnings("serial")
public class TaskNotFoundException extends RuntimeException {

    private final Long taskId;

    public TaskNotFoundException(Long taskId) {
        super("Task " + taskId + " does not exist");
        this.taskId = taskId;
    }

    public Long taskId() {
        return taskId;
    }
}
