package com.javiermediavillavegas.todoapp.domain.services;

import com.javiermediavillavegas.todoapp.domain.exception.UserNotFoundException;
import com.javiermediavillavegas.todoapp.domain.services.inports.EnsureUserExists;
import com.javiermediavillavegas.todoapp.domain.services.outports.UserPersistence;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Checks that a user exists, for the services of operations that need one. */
@Service
@Transactional
public class EnsureUserExistsService implements EnsureUserExists {

    private final UserPersistence userPersistence;

    public EnsureUserExistsService(UserPersistence userPersistence) {
        this.userPersistence = Objects.requireNonNull(userPersistence);
    }

    @Override
    public void ensureExists(Long userId) {
        Objects.requireNonNull(userId);
        if (!userPersistence.exists(userId)) {
            throw new UserNotFoundException(userId);
        }
    }
}
