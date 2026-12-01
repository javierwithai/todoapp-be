package com.javiermediavillavegas.todoapp.domain.services.outports;

import com.javiermediavillavegas.todoapp.domain.model.NewUser;
import com.javiermediavillavegas.todoapp.domain.model.User;

/** The saved users. */
public interface UserPersistence {

    /** Persists a new user and returns it with its assigned id. */
    User save(NewUser newUser);

    /** Whether there is a saved user with this id. */
    boolean exists(Long userId);
}
