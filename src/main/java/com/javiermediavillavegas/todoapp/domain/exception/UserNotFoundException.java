package com.javiermediavillavegas.todoapp.domain.exception;

/**
 * Thrown when there is no user with the given id. It carries no HTTP information: the controller's exception handler
 * turns it into a response.
 */
// Exceptions are Serializable only because Throwable is. The app never uses Java serialization, so a
// serialVersionUID would protect nothing.
@SuppressWarnings("serial")
public class UserNotFoundException extends RuntimeException {

    private final Long userId;

    public UserNotFoundException(Long userId) {
        super("User " + userId + " does not exist");
        this.userId = userId;
    }

    public Long userId() {
        return userId;
    }
}
