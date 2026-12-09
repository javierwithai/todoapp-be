package com.javiermediavillavegas.todoapp.domain.exception;

import com.javiermediavillavegas.todoapp.domain.model.TaskState;

/** Thrown when a task cannot go from its current state to the requested one. */
// Exceptions are Serializable only because Throwable is. The app never uses Java serialization, so a
// serialVersionUID would protect nothing.
@SuppressWarnings("serial")
public class IllegalStateTransitionException extends RuntimeException {

    private final Long taskId;
    private final TaskState from;
    private final TaskState to;

    /**
     * @param taskId the task asked to change
     * @param from   the state it is in
     * @param to     the state asked for
     */
    public IllegalStateTransitionException(Long taskId, TaskState from, TaskState to) {
        super("Task " + taskId + " cannot change from " + from + " to " + to);
        this.taskId = taskId;
        this.from = from;
        this.to = to;
    }

    public Long taskId() {
        return taskId;
    }

    public TaskState from() {
        return from;
    }

    public TaskState to() {
        return to;
    }
}
