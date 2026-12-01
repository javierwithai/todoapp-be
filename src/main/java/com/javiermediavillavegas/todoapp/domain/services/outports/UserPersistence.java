package com.javiermediavillavegas.todoapp.domain.services.outports;

import com.javiermediavillavegas.todoapp.domain.model.NewUser;
import com.javiermediavillavegas.todoapp.domain.model.User;

/** Persists a new user and returns it with its assigned id. */
public interface UserPersistence {

    User save(NewUser newUser);
}
