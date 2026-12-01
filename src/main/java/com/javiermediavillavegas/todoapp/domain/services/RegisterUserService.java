package com.javiermediavillavegas.todoapp.domain.services;

import com.javiermediavillavegas.todoapp.domain.model.NewUser;
import com.javiermediavillavegas.todoapp.domain.model.User;
import com.javiermediavillavegas.todoapp.domain.services.inports.RegisterUser;
import com.javiermediavillavegas.todoapp.domain.services.outports.UserPersistence;
import com.javiermediavillavegas.todoapp.domain.validators.UserValidator;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registers a user: trims the name and surname, validates them (UserValidator), and saves the new user with its
 * creation time. The transaction boundary is here (ARCHITECTURE.md, SERVICES).
 */
@Service
@Transactional
public class RegisterUserService implements RegisterUser {

    private final UserPersistence userPersistence;
    private final Clock clock;

    public RegisterUserService(UserPersistence userPersistence, Clock clock) {
        this.userPersistence = Objects.requireNonNull(userPersistence);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public User register(Input input) {
        Objects.requireNonNull(input);
        // strip() removes Unicode whitespace too, the same whitespace the validator treats as blank.
        String name = input.name().strip();
        String surname = input.surname().strip();
        UserValidator.validate(name, surname);
        return userPersistence.save(new NewUser(name, surname, Instant.now(clock)));
    }
}
