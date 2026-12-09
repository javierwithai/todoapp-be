package com.javiermediavillavegas.todoapp.repository.task;

import com.javiermediavillavegas.todoapp.repository.task.adapter.TaskEntityAdapter;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Exists only to be removed: TaskRepository.lock is a placeholder until the Repository layer of TODO_APP-50
 * implements it (WAY_OF_WORKING.md, ADDING NEW FUNCTIONALITY).
 */
class TaskRepositoryStateChangePlaceholderTest {

    private final TaskRepository repository = new TaskRepository(Mockito.mock(TaskJpaRepository.class),
            Mockito.mock(TaskEntityAdapter.class));

    @Test
    void lockIsNotImplementedYet() {
        assertThatThrownBy(() -> repository.lock(12L)).isInstanceOf(UnsupportedOperationException.class);
    }
}
