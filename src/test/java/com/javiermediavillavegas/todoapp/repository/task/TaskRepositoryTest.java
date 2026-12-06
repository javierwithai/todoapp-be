package com.javiermediavillavegas.todoapp.repository.task;

import com.javiermediavillavegas.todoapp.DatabaseTest;
import com.javiermediavillavegas.todoapp.domain.model.NewTask;
import com.javiermediavillavegas.todoapp.domain.model.NewUser;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import com.javiermediavillavegas.todoapp.repository.task.adapter.TaskEntityAdapter;
import com.javiermediavillavegas.todoapp.repository.task.entity.TaskEntity;
import com.javiermediavillavegas.todoapp.repository.user.UserRepository;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests of the task repository against the TestContainers MySQL (TESTING.md, TEST DESIGN). Each test is rolled back.
 * Reading back flushes and clears the persistence context first, so the values really come from MySQL.
 */
@DatabaseTest
class TaskRepositoryTest {

    private static final Instant CREATED = Instant.parse("2026-12-01T09:30:00.123456Z");
    private static final Instant COMPLETED = Instant.parse("2026-12-02T18:45:10.654321Z");

    /** An id no test gets close to: MySQL assigns them counting from 1. */
    private static final Long UNUSED_USER_ID = 1_000_000_000L;

    // U+1F95B, a glass of milk: one character written with two UTF-16 units, four bytes in UTF-8.
    private static final String EMOJI = "\uD83E\uDD5B";

    @Autowired
    private TaskRepository repository;

    @Autowired
    private TaskJpaRepository tasks;

    @Autowired
    private TaskEntityAdapter adapter;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbc;

    private Long userId;

    @BeforeEach
    void saveTheUserOfTheTasks() {
        userId = userRepository.save(new NewUser("Ada", "Lovelace", CREATED)).id();
    }

    @Test
    void savesAPendingTaskThatReadsBackIdentical() {
        Task saved = repository.save(new NewTask(userId, "Buy milk", "Get milk", CREATED));

        assertThat(saved.state()).isEqualTo(TaskState.PENDING);
        assertThat(saved.completionDate()).isNull();
        assertThat(readBack(saved)).isEqualTo(
                new Task(saved.id(), userId, "Buy milk", "Get milk", TaskState.PENDING, CREATED, null));
    }

    @Test
    void givesEachTaskItsOwnId() {
        Task first = repository.save(new NewTask(userId, "Buy milk", "Get milk", CREATED));
        Task second = repository.save(new NewTask(userId, "Walk the dog", "Around the park", CREATED));

        assertThat(first.id()).isNotNull().isNotEqualTo(second.id());
    }

    @Test
    void savesTasksWithTheSameTitleAndDescription() {
        Task first = repository.save(new NewTask(userId, "Buy milk", "Get milk", CREATED));
        Task second = repository.save(new NewTask(userId, "Buy milk", "Get milk", CREATED));

        assertThat(first.id()).isNotEqualTo(second.id());
        assertThat(tasks.count()).isEqualTo(2);
    }

    @Test
    void readsBackAnInProgressTask() {
        TaskEntity entity =
                tasks.save(new TaskEntity(userId, "Buy milk", "Get milk", TaskState.IN_PROGRESS, CREATED, null));

        Task task = readBack(adapter.toModel(entity));

        assertThat(task.state()).isEqualTo(TaskState.IN_PROGRESS);
        assertThat(task.completionDate()).isNull();
    }

    @Test
    void readsBackACompletedTaskWithItsCompletionDate() {
        TaskEntity entity =
                tasks.save(new TaskEntity(userId, "Buy milk", "Get milk", TaskState.COMPLETED, CREATED, COMPLETED));

        Task task = readBack(adapter.toModel(entity));

        assertThat(task.state()).isEqualTo(TaskState.COMPLETED);
        assertThat(task.completionDate()).isEqualTo(COMPLETED);
    }

    @Test
    void storesATitleOfExactly100Characters() {
        String title = EMOJI.repeat(100);

        Task saved = repository.save(new NewTask(userId, title, "Get milk", CREATED));

        assertThat(readBack(saved).title()).isEqualTo(title);
    }

    @Test
    void storesADescriptionOfExactly1000Characters() {
        String description = EMOJI.repeat(1000);

        Task saved = repository.save(new NewTask(userId, "Buy milk", description, CREATED));

        assertThat(readBack(saved).description()).isEqualTo(description);
    }

    @Test
    void storesLineBreaksAndTabsInTheDescription() {
        String description = "2 bottles\r\nSemi-skimmed\n\tor whole";

        Task saved = repository.save(new NewTask(userId, "Buy milk", description, CREATED));

        assertThat(readBack(saved).description()).isEqualTo(description);
    }

    @Test
    void keepsTheCreationDateToTheMicrosecond() {
        Instant withNanoseconds = Instant.parse("2026-12-01T09:30:00.123456789Z");

        Task saved = repository.save(new NewTask(userId, "Buy milk", "Get milk", withNanoseconds));

        assertThat(saved.creationDate()).isEqualTo(Instant.parse("2026-12-01T09:30:00.123456Z"));
        assertThat(readBack(saved).creationDate()).isEqualTo(saved.creationDate());
    }

    @Test
    void storesTheDatesInUtc() {
        TaskEntity entity =
                tasks.save(new TaskEntity(userId, "Buy milk", "Get milk", TaskState.COMPLETED, CREATED, COMPLETED));
        entityManager.flush();

        String stored = jdbc.queryForObject(
                "SELECT CONCAT(DATE_FORMAT(creation_date, '%Y-%m-%d %H:%i:%s.%f'), ' / ',"
                        + " DATE_FORMAT(completion_date, '%Y-%m-%d %H:%i:%s.%f')) FROM tasks WHERE id = ?",
                String.class, entity.getId());

        assertThat(stored).isEqualTo("2026-12-01 09:30:00.123456 / 2026-12-02 18:45:10.654321");
    }

    @Test
    void refusesATaskOfAUserThatDoesNotExist() {
        NewTask newTask = new NewTask(UNUSED_USER_ID, "Buy milk", "Get milk", CREATED);

        assertThatThrownBy(() -> repository.save(newTask)).isInstanceOf(DataIntegrityViolationException.class);
    }

    private Task readBack(Task saved) {
        entityManager.flush();
        entityManager.clear();
        return adapter.toModel(tasks.findById(saved.id()).orElseThrow());
    }
}
