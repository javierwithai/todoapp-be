package com.javiermediavillavegas.todoapp.domain.model;

import java.time.Instant;
import java.util.Objects;

/** A persisted user. */
public record User(Long id, String name, String surname, Instant creationDate) {

    public User {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(surname);
        Objects.requireNonNull(creationDate);
    }
}
