package com.javiermediavillavegas.todoapp.domain.exception;

/**
 * Thrown when the requesting user does not have permission to perform an operation on another user. It carries no HTTP
 * information: the controller's exception handler turns it into a response.
 */
// Exceptions are Serializable only because Throwable is. The app never uses Java serialization, so a
// serialVersionUID would protect nothing.
@SuppressWarnings("serial")
public class OperationNotAllowedException extends RuntimeException {

    private final Long requestingUserId;
    private final Long userId;

    /**
     * @param requestingUserId the user performing the request
     * @param userId           the user being acted on
     */
    public OperationNotAllowedException(Long requestingUserId, Long userId) {
        super("User " + requestingUserId + " is not allowed to perform this operation for user " + userId);
        this.requestingUserId = requestingUserId;
        this.userId = userId;
    }

    public Long requestingUserId() {
        return requestingUserId;
    }

    public Long userId() {
        return userId;
    }
}
