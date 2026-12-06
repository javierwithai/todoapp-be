package com.javiermediavillavegas.todoapp.repository.task;

import com.javiermediavillavegas.todoapp.DatabaseTest;
import com.javiermediavillavegas.todoapp.domain.model.NewTask;
import com.javiermediavillavegas.todoapp.domain.model.NewUser;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import com.javiermediavillavegas.todoapp.repository.task.entity.TaskEntity;
import com.javiermediavillavegas.todoapp.repository.user.UserRepository;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests of finding the tasks of a user against the TestContainers MySQL (TESTING.md, TEST DESIGN). Each test is rolled
 * back. The persistence context is flushed and cleared before finding, so the tasks really come from MySQL.
 */
@DatabaseTest
class TaskRepositoryFindByUserIdTest {

    private static final Instant FIRST = Instant.parse("2026-12-01T09:30:00.123456Z");
    private static final Instant SECOND = Instant.parse("2026-12-02T10:00:00.000001Z");
    private static final Instant THIRD = Instant.parse("2026-12-03T11:15:00.999999Z");
    private static final Instant COMPLETED = Instant.parse("2026-12-04T18:45:10.654321Z");

    @Autowired
    private TaskRepository repository;

    @Autowired
    private TaskJpaRepository tasks;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    private Long userId;
    private Long otherUserId;

    @BeforeEach
    void saveTheUsers() {
        userId = userRepository.save(new NewUser("Ada", "Lovelace", FIRST)).id();
        otherUserId = userRepository.save(new NewUser("Grace", "Hopper", FIRST)).id();
    }

    @Test
    void findsNoTasksWhenThereAreNoTasksAtAll() {
        List<Task> found = findByUserId(userId);

        assertThat(found).isEmpty();
    }

    @Test
    void findsNoTasksWhenOnlyOtherUsersHaveTasks() {
        repository.save(new NewTask(otherUserId, "Walk the dog", "Around the park", FIRST));

        List<Task> found = findByUserId(userId);

        assertThat(found).isEmpty();
    }

    @Test
    void findsTheTaskWhenItIsTheOnlyOneInTheDatabase() {
        Task saved = repository.save(new NewTask(userId, "Buy milk", "Get milk", FIRST));

        List<Task> found = findByUserId(userId);

        assertThat(found).containsExactly(
                new Task(saved.id(), userId, "Buy milk", "Get milk", TaskState.PENDING, FIRST, null));
    }

    @Test
    void findsOnlyTheTaskOfTheUserWhenOtherUsersHaveTasksToo() {
        Task saved = repository.save(new NewTask(userId, "Buy milk", "Get milk", FIRST));
        repository.save(new NewTask(otherUserId, "Walk the dog", "Around the park", FIRST));

        List<Task> found = findByUserId(userId);

        assertThat(found).containsExactly(
                new Task(saved.id(), userId, "Buy milk", "Get milk", TaskState.PENDING, FIRST, null));
    }

    @Test
    void findsTwoTasksInAnyStateOldestFirstWhenNoOtherUserHasTasks() {
        Task pending = repository.save(new NewTask(userId, "Buy milk", "Get milk", FIRST));
        TaskEntity completed =
                tasks.save(new TaskEntity(userId, "Pay rent", "Before the 5th", TaskState.COMPLETED, SECOND, COMPLETED));

        List<Task> found = findByUserId(userId);

        assertThat(found).containsExactly(
                new Task(pending.id(), userId, "Buy milk", "Get milk", TaskState.PENDING, FIRST, null),
                new Task(completed.getId(), userId, "Pay rent", "Before the 5th", TaskState.COMPLETED, SECOND,
                        COMPLETED));
    }

    @Test
    void findsOnlyTheTasksOfTheUserOldestFirstWhenOtherUsersHaveTasksBetweenThem() {
        Task first = repository.save(new NewTask(userId, "Buy milk", "Get milk", FIRST));
        repository.save(new NewTask(otherUserId, "Walk the dog", "Around the park", SECOND));
        Task third = repository.save(new NewTask(userId, "Pay rent", "Before the 5th", THIRD));

        List<Task> found = findByUserId(userId);

        assertThat(found).containsExactly(
                new Task(first.id(), userId, "Buy milk", "Get milk", TaskState.PENDING, FIRST, null),
                new Task(third.id(), userId, "Pay rent", "Before the 5th", TaskState.PENDING, THIRD, null));
    }

    @Test
    void ordersByCreationDateAndNotByTheOrderTheTasksWereSaved() {
        Task newer = repository.save(new NewTask(userId, "Pay rent", "Before the 5th", THIRD));
        Task older = repository.save(new NewTask(userId, "Buy milk", "Get milk", FIRST));

        List<Task> found = findByUserId(userId);

        assertThat(found).containsExactly(
                new Task(older.id(), userId, "Buy milk", "Get milk", TaskState.PENDING, FIRST, null),
                new Task(newer.id(), userId, "Pay rent", "Before the 5th", TaskState.PENDING, THIRD, null));
    }

    @Test
    void ordersTasksWithTheSameCreationDateById() {
        Task lowerId = repository.save(new NewTask(userId, "Buy milk", "Get milk", FIRST));
        Task higherId = repository.save(new NewTask(userId, "Pay rent", "Before the 5th", FIRST));

        List<Task> found = findByUserId(userId);

        assertThat(found).containsExactly(
                new Task(lowerId.id(), userId, "Buy milk", "Get milk", TaskState.PENDING, FIRST, null),
                new Task(higherId.id(), userId, "Pay rent", "Before the 5th", TaskState.PENDING, FIRST, null));
    }

    private List<Task> findByUserId(Long id) {
        entityManager.flush();
        entityManager.clear();
        return repository.findByUserId(id);
    }
}
