package com.javiermediavillavegas.todoapp.domain.services.inports;

import com.javiermediavillavegas.todoapp.domain.model.User;
import java.util.Objects;

/** Registers a user. */
public interface RegisterUser {

    User register(Input input);

    /** Details supplied when registering a user, as received: the service trims and validates them. */
    record Input(String name, String surname) {

        public Input {
            Objects.requireNonNull(name);
            Objects.requireNonNull(surname);
        }
    }
}
