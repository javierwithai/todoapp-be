package com.javiermediavillavegas.todoapp.repository.task;

import com.javiermediavillavegas.todoapp.repository.task.adapter.TaskEntityAdapter;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Exists only to be removed: TaskRepository.findByUserId is a placeholder until the Repository layer of TODO_APP-49
 * implements it (WAY_OF_WORKING.md, ADDING NEW FUNCTIONALITY).
 */
class TaskRepositoryFindByUserIdPlaceholderTest {

    @Test
    void findByUserIdIsNotImplementedYet() {
        TaskRepository repository = new TaskRepository(Mockito.mock(TaskJpaRepository.class),
                Mockito.mock(TaskEntityAdapter.class));

        assertThatThrownBy(() -> repository.findByUserId(7L)).isInstanceOf(UnsupportedOperationException.class);
    }
}
