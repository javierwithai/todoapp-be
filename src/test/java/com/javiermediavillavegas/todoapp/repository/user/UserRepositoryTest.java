package com.javiermediavillavegas.todoapp.repository.user;

import com.javiermediavillavegas.todoapp.DatabaseTest;
import com.javiermediavillavegas.todoapp.domain.model.NewUser;
import com.javiermediavillavegas.todoapp.domain.model.User;
import com.javiermediavillavegas.todoapp.repository.user.adapter.UserEntityAdapter;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests of the user repository against the TestContainers MySQL (TESTING.md, TEST DESIGN). Each test is rolled back.
 * Reading back flushes and clears the persistence context first, so the values really come from MySQL.
 */
@DatabaseTest
class UserRepositoryTest {

    private static final Instant CREATED = Instant.parse("2026-12-01T09:30:00.123456Z");

    @Autowired
    private UserRepository repository;

    @Autowired
    private UserJpaRepository users;

    @Autowired
    private UserEntityAdapter adapter;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void savesAUserThatReadsBackIdentical() {
        User saved = repository.save(new NewUser("Ada", "Lovelace", CREATED));

        assertThat(readBack(saved)).isEqualTo(new User(saved.id(), "Ada", "Lovelace", CREATED));
    }

    @Test
    void givesEachUserItsOwnId() {
        User first = repository.save(new NewUser("Ada", "Lovelace", CREATED));
        User second = repository.save(new NewUser("Grace", "Hopper", CREATED));

        assertThat(first.id()).isNotNull().isNotEqualTo(second.id());
    }

    @Test
    void savesUsersWithTheSameNameAndSurname() {
        User first = repository.save(new NewUser("Ada", "Lovelace", CREATED));
        User second = repository.save(new NewUser("Ada", "Lovelace", CREATED));

        assertThat(first.id()).isNotEqualTo(second.id());
        assertThat(users.count()).isEqualTo(2);
    }

    @Test
    void storesANameAndSurnameOfExactly25Characters() {
        User saved = repository.save(new NewUser("abcdefghijklmnopqrstuvwxy", "abcdefghijklmnopqrstuvwxy", CREATED));

        assertThat(readBack(saved).name()).isEqualTo("abcdefghijklmnopqrstuvwxy");
    }

    @Test
    void stores25AccentedCharactersSinceTheLimitIsInCharactersNotBytes() {
        // 25 characters, 50 bytes in UTF-8.
        String twentyFiveAccentedLetters = "é".repeat(25);

        User saved = repository.save(new NewUser(twentyFiveAccentedLetters, "Lovelace", CREATED));

        assertThat(readBack(saved).name()).isEqualTo(twentyFiveAccentedLetters);
    }

    @Test
    void keepsTheCreationDateToTheMicrosecond() {
        Instant withNanoseconds = Instant.parse("2026-12-01T09:30:00.123456789Z");

        User saved = repository.save(new NewUser("Ada", "Lovelace", withNanoseconds));

        assertThat(saved.creationDate()).isEqualTo(Instant.parse("2026-12-01T09:30:00.123456Z"));
        assertThat(readBack(saved).creationDate()).isEqualTo(saved.creationDate());
    }

    @Test
    void storesTheCreationDateInUtc() {
        User saved = repository.save(new NewUser("Ada", "Lovelace", CREATED));
        entityManager.flush();

        String stored = jdbc.queryForObject(
                "SELECT DATE_FORMAT(creation_date, '%Y-%m-%d %H:%i:%s.%f') FROM users WHERE id = ?", String.class,
                saved.id());

        assertThat(stored).isEqualTo("2026-12-01 09:30:00.123456");
    }

    private User readBack(User saved) {
        entityManager.flush();
        entityManager.clear();
        return adapter.toModel(users.findById(saved.id()).orElseThrow());
    }
}
