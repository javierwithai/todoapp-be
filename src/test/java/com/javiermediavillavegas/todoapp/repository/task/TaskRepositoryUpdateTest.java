package com.javiermediavillavegas.todoapp.repository.task;

import com.javiermediavillavegas.todoapp.DatabaseTest;
import com.javiermediavillavegas.todoapp.domain.model.NewTask;
import com.javiermediavillavegas.todoapp.domain.model.NewUser;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import com.javiermediavillavegas.todoapp.repository.user.UserRepository;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests of saving a state change against the TestContainers MySQL (TESTING.md, TEST DESIGN). Each test is rolled back.
 * The persistence context is flushed and cleared before finding, so the task really comes from MySQL.
 */
@DatabaseTest
class TaskRepositoryUpdateTest {

    private static final Instant CREATED = Instant.parse("2026-12-01T09:30:00.123456Z");
    private static final Instant COMPLETED = Instant.parse("2026-12-09T10:00:00.654321Z");

    @Autowired
    private TaskRepository repository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    private Long userId;
    private Long taskId;

    @BeforeEach
    void saveAPendingTask() {
        userId = userRepository.save(new NewUser("Ada", "Lovelace", CREATED)).id();
        taskId = repository.save(new NewTask(userId, "Buy milk", "Get milk", CREATED)).id();
    }

    @Test
    void savesTheStateAndTheCompletionDate() {
        Task updated = repository.update(task(taskId, TaskState.COMPLETED, COMPLETED));

        assertThat(updated).isEqualTo(task(taskId, TaskState.COMPLETED, COMPLETED));
        assertThat(storedTask(taskId)).isEqualTo(task(taskId, TaskState.COMPLETED, COMPLETED));
    }

    @Test
    void keepsTheCompletionDateInMicroseconds() {
        Instant withNanoseconds = Instant.parse("2026-12-09T10:00:00.654321987Z");

        Task updated = repository.update(task(taskId, TaskState.COMPLETED, withNanoseconds));

        assertThat(updated).isEqualTo(task(taskId, TaskState.COMPLETED, COMPLETED));
        assertThat(storedTask(taskId)).isEqualTo(task(taskId, TaskState.COMPLETED, COMPLETED));
    }

    @Test
    void removesTheCompletionDate() {
        repository.update(task(taskId, TaskState.COMPLETED, COMPLETED));
        entityManager.flush();

        repository.update(task(taskId, TaskState.IN_PROGRESS, null));

        assertThat(storedTask(taskId)).isEqualTo(task(taskId, TaskState.IN_PROGRESS, null));
    }

    @Test
    void savesNothingButTheStateAndTheCompletionDate() {
        Task withOtherValues = new Task(taskId, userId, "Other title", "Other description", TaskState.IN_PROGRESS,
                COMPLETED, null);

        repository.update(withOtherValues);

        assertThat(storedTask(taskId)).isEqualTo(task(taskId, TaskState.IN_PROGRESS, null));
    }

    @Test
    void leavesTheOtherTasksAsTheyWere() {
        Long otherTaskId = repository.save(new NewTask(userId, "Buy milk", "Get milk", CREATED)).id();

        repository.update(task(taskId, TaskState.COMPLETED, COMPLETED));

        assertThat(storedTask(otherTaskId)).isEqualTo(task(otherTaskId, TaskState.PENDING, null));
    }

    private Task task(Long id, TaskState state, Instant completionDate) {
        return new Task(id, userId, "Buy milk", "Get milk", state, CREATED, completionDate);
    }

    private Task storedTask(Long id) {
        entityManager.flush();
        entityManager.clear();
        return repository.find(id).orElseThrow();
    }
}
