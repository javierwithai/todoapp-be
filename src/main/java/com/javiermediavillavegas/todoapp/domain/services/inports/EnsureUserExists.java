package com.javiermediavillavegas.todoapp.domain.services.inports;

import com.javiermediavillavegas.todoapp.domain.exception.UserNotFoundException;

/** Stops an operation that needs a user who does not exist. */
public interface EnsureUserExists {

    /** @throws UserNotFoundException if there is no user with this id */
    void ensureExists(Long userId);
}
