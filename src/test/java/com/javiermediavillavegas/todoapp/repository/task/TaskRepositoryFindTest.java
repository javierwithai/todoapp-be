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
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests of finding a task by its id against the TestContainers MySQL (TESTING.md, TEST DESIGN). Each test is rolled
 * back. The persistence context is flushed and cleared before finding, so the task really comes from MySQL.
 */
@DatabaseTest
class TaskRepositoryFindTest {

    private static final Instant CREATED = Instant.parse("2026-12-01T09:30:00.123456Z");
    private static final Instant COMPLETED = Instant.parse("2026-12-02T18:45:10.654321Z");

    /** An id no test gets close to: MySQL assigns them counting from 1. */
    private static final Long UNUSED_TASK_ID = 1_000_000_000L;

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

    private Long userId;
    private Long otherUserId;

    @BeforeEach
    void saveTheUsers() {
        userId = userRepository.save(new NewUser("Ada", "Lovelace", CREATED)).id();
        otherUserId = userRepository.save(new NewUser("Grace", "Hopper", CREATED)).id();
    }

    @Test
    void findsNothingWhenThereAreNoTasks() {
        Optional<Task> found = find(UNUSED_TASK_ID);

        assertThat(found).isEmpty();
    }

    @Test
    void findsNothingWhenOtherTasksExistButNotThisOne() {
        repository.save(new NewTask(userId, "Buy milk", "Get milk", CREATED));
        repository.save(new NewTask(userId, "Walk the dog", "Around the park", CREATED));

        Optional<Task> found = find(UNUSED_TASK_ID);

        assertThat(found).isEmpty();
    }

    @Test
    void findsTheTaskWhenItIsTheOnlyOne() {
        Task saved = repository.save(new NewTask(userId, "Buy milk", "Get milk", CREATED));

        Optional<Task> found = find(saved.id());

        assertThat(found).contains(
                new Task(saved.id(), userId, "Buy milk", "Get milk", TaskState.PENDING, CREATED, null));
    }

    @Test
    void findsTheTaskWhenTasksOfOtherUsersExistToo() {
        Task saved = repository.save(new NewTask(userId, "Buy milk", "Get milk", CREATED));
        repository.save(new NewTask(otherUserId, "Walk the dog", "Around the park", CREATED));

        Optional<Task> found = find(saved.id());

        assertThat(found).contains(
                new Task(saved.id(), userId, "Buy milk", "Get milk", TaskState.PENDING, CREATED, null));
    }

    @Test
    void findsACompletedTaskWithItsCompletionDate() {
        TaskEntity entity =
                tasks.save(new TaskEntity(userId, "Buy milk", "Get milk", TaskState.COMPLETED, CREATED, COMPLETED));

        Optional<Task> found = find(entity.getId());

        assertThat(found).contains(new Task(
                entity.getId(), userId, "Buy milk", "Get milk", TaskState.COMPLETED, CREATED, COMPLETED));
    }

    private Optional<Task> find(Long taskId) {
        entityManager.flush();
        entityManager.clear();
        return repository.find(taskId);
    }
}
