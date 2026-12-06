package com.javiermediavillavegas.todoapp.domain.exception;

/**
 * Thrown when a task exists but belongs to another user than the one it was asked for. The business layer tells the
 * truth here; it is the HTTP bridge that deliberately hides it, answering the same as for a task that does not exist,
 * so that nobody can tell whether a task exists for someone else.
 */
// Exceptions are Serializable only because Throwable is. The app never uses Java serialization, so a
// serialVersionUID would protect nothing.
@SuppressWarnings("serial")
public class TaskNotOwnedException extends RuntimeException {

    private final Long taskId;
    private final Long userId;

    /**
     * @param taskId the task asked for
     * @param userId the user whose tasks were asked for
     */
    public TaskNotOwnedException(Long taskId, Long userId) {
        super("Task " + taskId + " does not belong to user " + userId);
        this.taskId = taskId;
        this.userId = userId;
    }

    public Long taskId() {
        return taskId;
    }

    public Long userId() {
        return userId;
    }
}
