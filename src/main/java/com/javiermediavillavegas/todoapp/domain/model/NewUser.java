package com.javiermediavillavegas.todoapp.domain.model;

import java.time.Instant;
import java.util.Objects;

/**
 * A user to be registered, before persistence assigns its id. Its values are validated by the service (UserValidator)
 * before it is created: the model itself holds no validation logic.
 */
public record NewUser(String name, String surname, Instant creationDate) {

    public NewUser {
        Objects.requireNonNull(name);
        Objects.requireNonNull(surname);
        Objects.requireNonNull(creationDate);
    }
}
