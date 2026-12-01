package com.javiermediavillavegas.todoapp.repository.user;

import com.javiermediavillavegas.todoapp.DatabaseTest;
import com.javiermediavillavegas.todoapp.domain.model.NewUser;
import com.javiermediavillavegas.todoapp.domain.model.User;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

/** Tests of looking up a user in the user repository against the TestContainers MySQL. Each test is rolled back. */
@DatabaseTest
class UserRepositoryExistsTest {

    private static final Instant CREATED = Instant.parse("2026-12-01T09:30:00Z");

    /** An id no test gets close to: MySQL assigns them counting from 1. */
    private static final Long UNUSED_ID = 1_000_000_000L;

    @Autowired
    private UserRepository repository;

    @Test
    void findsNoUserWhenThereAreNone() {
        boolean exists = repository.exists(UNUSED_ID);

        assertThat(exists).isFalse();
    }

    @Test
    void findsASavedUser() {
        User saved = repository.save(new NewUser("Ada", "Lovelace", CREATED));

        boolean exists = repository.exists(saved.id());

        assertThat(exists).isTrue();
    }

    @Test
    void findsNoUserWhenOnlyOtherUsersExist() {
        repository.save(new NewUser("Ada", "Lovelace", CREATED));
        repository.save(new NewUser("Grace", "Hopper", CREATED));

        boolean exists = repository.exists(UNUSED_ID);

        assertThat(exists).isFalse();
    }
}
