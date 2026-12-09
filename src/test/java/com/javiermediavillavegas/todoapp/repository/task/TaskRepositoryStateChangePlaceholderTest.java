package com.javiermediavillavegas.todoapp.repository.task;

import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import com.javiermediavillavegas.todoapp.repository.task.adapter.TaskEntityAdapter;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Exists only to be removed: TaskRepository.lock and update are placeholders until the Repository layer of TODO_APP-50
 * implements them (WAY_OF_WORKING.md, ADDING NEW FUNCTIONALITY).
 */
class TaskRepositoryStateChangePlaceholderTest {

    private final TaskRepository repository = new TaskRepository(Mockito.mock(TaskJpaRepository.class),
            Mockito.mock(TaskEntityAdapter.class));

    @Test
    void lockIsNotImplementedYet() {
        assertThatThrownBy(() -> repository.lock(12L)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void updateIsNotImplementedYet() {
        Task task = new Task(12L, 7L, "Buy milk", "Get milk", TaskState.PENDING,
                Instant.parse("2026-12-01T09:30:00Z"), null);

        assertThatThrownBy(() -> repository.update(task)).isInstanceOf(UnsupportedOperationException.class);
    }
}
